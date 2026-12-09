/*
 * 标签/票据 bitmap 打印
 *
 * 流程(自上而下, 只认纸张的物理尺寸):
 * 1) 纸张尺寸: 由系统设置(utils/printSetting.js)里的宽/高/分辨率给出, 单位 mm;
 * 2) getTicketPixelSize(): mm 换算成 dot, 这个尺寸就是 canvas 的宽高;
 * 3) renderTicket(): 在 canvas 上按 mm 折算出的字号/间距排版, 取整张 getImageData;
 * 4) printTicket(): 整张位图交给小票机(ESC/POS GS v 0)或标签机(TSPL)发送。
 *
 * 打印方式(标签/票据)也只认系统设置, 不再按蓝牙设备名/型号猜测。
 *
 * 注意: 内容不做任何裁剪, 纸多大就画多大、发多大。
 *
 * 二维码: 由 payload.qr 传入内容, 用 qrcode-generator 算出黑白矩阵后逐模块画黑块,
 * 随同一张位图打印, 不依赖打印机固件的二维码指令(避免 TSC/ESC 指令混用打出乱码)。
 * 位置在纸张右下角: 底边与最后一行文字的底边齐平, 右侧留 QR_STYLE.rightMm;
 * 不参与 rows 的流式排版, 因此不会改变标签尺寸。
 */
import qrcode from 'qrcode-generator'
import * as printerAdapter from '../PrinterAdapter.js'
import { getPaper, getPrintMode, PRINT_MODE_TICKET } from '../printSetting.js'

/*
 * 1. 纸张尺寸(mm) —— 由系统设置(utils/printSetting.js)给出, 默认 70x70mm 标签纸
 * - 标签机: widthMm = 标签宽, heightMm = 标签高;
 * - 小票机: widthMm = 有效打印宽度(58mm 机填 48, 80mm 机填 72), heightMm = 一张票想用的长度;
 * - dotsPerMm 由机器分辨率决定: 203dpi = 8, 300dpi = 12。
 * 排版函数都接受纸张参数, 不传时读一次设置, 保证同一张标签内尺寸不会中途变化。
 */
const PAPER_GAP_MM = 2 // 两张标签之间的间隙(mm), 连续纸/小票机填 0

/*
 * 2. 画布/位图尺寸(dot): 完全由纸张 mm 换算而来
 * 宽度按 8 的倍数对齐, 因为位图是一行一个字节一个字节打的
 */
export const getTicketPixelSize = (paper) => {
	const config = paper || getPaper()
	const width = Math.ceil(config.widthMm * config.dotsPerMm)
	const height = Math.ceil(config.heightMm * config.dotsPerMm)
	return {
		width: Math.ceil(width / 8) * 8,
		height
	}
}

/*
 * 3. 版式参数, 同样用 mm 描述, 这样换纸张尺寸时内容会按纸缩放, 不用逐个改数字
 * 70x70mm 下: 上下内边距 2.2mm, 每行行高 5.8mm, 10 行明细 + 1 条分割线约占 505 dot,
 * 剩余空间留在纸尾, 内容不会压到纸张边缘。
 */
const TICKET_STYLE = {
	paddingMm: 2.2, // 左右/顶部内边距(mm)
	rowSizeMm: 3.2, // 明细行字号(mm 折算成 dot)
	minSizeMm: 2.2, // 内容过长时字号最多缩到这个值(mm), 再放不下就截断
	rowHeightMm: 5.8, // 明细行行高(mm), 固定行高保证行间不重叠
	dividerGapMm: 1.6, // 分割线上下留白(mm)
	dividerWidth: 2 // 分割线粗细(dot, 不随 mm 缩放)
}

/*
 * 二维码版式(mm)
 * sizeMm 是含静区的正方形边长: 二维码标准要求四周各留 4 个模块的静区,
 * 模块太小时打印出来会糊、扫不出来, 所以 203dpi 下建议不小于 18mm
 */
const QR_STYLE = {
	sizeMm: 20, // 二维码边长(mm, 含 4 模块静区)
	rightMm: 4, // 二维码右边界距纸张右边缘的间距(mm); 下边界由最后一行文字决定
	gapMm: 1.6 // 与左侧文字的最小间距(mm)
}

/*
 * qrcode-generator 默认的 stringToBytes 是逐字符 c & 0xff(单字节截断),
 * 数字字母没事, 中文会被截成乱码; 这里覆盖成标准 UTF-8 编码,
 * 扫码端按 UTF-8 解码就能正常显示中文
 */
qrcode.stringToBytes = str => {
	const bytes = []
	for (let i = 0; i < str.length; i++) {
		let code = str.charCodeAt(i)
		if (code >= 0xd800 && code <= 0xdbff && i + 1 < str.length) { // 代理对(如 emoji)
			code = 0x10000 + ((code - 0xd800) << 10) + (str.charCodeAt(++i) - 0xdc00)
		}
		if (code < 0x80) {
			bytes.push(code)
		} else if (code < 0x800) {
			bytes.push(0xc0 | (code >> 6), 0x80 | (code & 0x3f))
		} else if (code < 0x10000) {
			bytes.push(0xe0 | (code >> 12), 0x80 | ((code >> 6) & 0x3f), 0x80 | (code & 0x3f))
		} else {
			bytes.push(0xf0 | (code >> 18), 0x80 | ((code >> 12) & 0x3f), 0x80 | ((code >> 6) & 0x3f), 0x80 | (
				code & 0x3f))
		}
	}
	return bytes
}

/*
 * 4. 发送参数: 位图数据量大, 单包越大、间隔越小越快
 * 100 字节是多数 BLE 打印机模组能接受的档位, 写失败会自动回落到 20 字节重发;
 * 若打印出现错行/乱码(说明该机型单包写不了这么大), 把 packetSize 改成 20、interval 改 20
 */
const TICKET_SEND = {
	packetSize: 100,
	interval: 0
}

// mm -> dot
const toDot = (value, paper) => Math.round(value * paper.dotsPerMm)

// 空值统一打成一条横杠, 避免标签上出现空白项看不懂
const EMPTY_TEXT = '—'

/**
 * 画一行"名目：数值": 名目常规体, 数值加粗
 * 内容超宽时先整行等比缩小字号(最小到 minSizeMm), 仍然放不下就把数值截断加省略号,
 * 保证每行都压在一行内、不会挤出纸张宽度
 */
const drawRow = (ctx, row, top, left, maxWidth, paper) => {
	const label = (row.label || '') + '：'
	const value = row.value == null || row.value === '' ? EMPTY_TEXT : String(row.value)
	const baseSize = toDot(TICKET_STYLE.rowSizeMm, paper)
	const minSize = toDot(TICKET_STYLE.minSizeMm, paper)

	let size = baseSize
	ctx.font = size + 'px sans-serif'
	let labelWidth = ctx.measureText(label).width
	ctx.font = 'bold ' + size + 'px sans-serif'
	let valueWidth = ctx.measureText(value).width

	if (labelWidth + valueWidth > maxWidth) {
		const scale = Math.max(minSize / baseSize, maxWidth / (labelWidth + valueWidth))
		size = Math.max(minSize, Math.floor(baseSize * scale))
		ctx.font = size + 'px sans-serif'
		labelWidth = ctx.measureText(label).width
		ctx.font = 'bold ' + size + 'px sans-serif'
		valueWidth = ctx.measureText(value).width
	}

	// 缩到最小字号还放不下: 数值逐字截断, 按加上省略号后的宽度算
	let text = value
	let truncated = false
	while (labelWidth + valueWidth > maxWidth && text.length > 1) {
		text = text.slice(0, -1)
		truncated = true
		ctx.font = 'bold ' + size + 'px sans-serif'
		valueWidth = ctx.measureText(text + '…').width
	}
	if (truncated) {
		text += '…'
	}

	ctx.font = size + 'px sans-serif'
	ctx.fillText(label, left, top)
	ctx.font = 'bold ' + size + 'px sans-serif'
	ctx.fillText(text, left + labelWidth + 2, top)
}

/**
 * 按内容算二维码矩阵与落位
 * 模块边长取整 dot, 位图化后黑块边缘才清晰; block 是含静区的实际边长(dot)
 * @param {String} content 二维码内容(中文按 UTF-8 编码)
 * @param {Object} anchor { right, bottom } 右边界/下边界的落点(dot), 由调用方按版式算好
 * @param {Object} paper 纸张配置, 决定 mm -> dot 的换算
 */
const buildQrcodeBox = (content, anchor, paper) => {
	const qr = qrcode(0, 'M') // 0 = 版本自动选--0 表示自动根据内容长度选择, M = 15% 纠错
	qr.addData(String(content), 'Byte') // 固定 Byte 模式, 才会走上面覆盖的 UTF-8 编码
	qr.make()
	const count = qr.getModuleCount()
	const cell = Math.max(1, Math.floor(toDot(QR_STYLE.sizeMm, paper) / (count + 8)))
	const block = (count + 8) * cell
	return {
		qr,
		count,
		cell,
		block,
		// 用右/下边界反推左上角: 右边界=纸张宽-rightMm, 下边界=最后一行文字的底边
		left: anchor.right - block,
		top: anchor.bottom - block
	}
}

// 把矩阵逐模块画成黑块(白底由 renderTicket 铺好, 静区自然就是白的)
const drawQrcode = (ctx, box) => {
	const x0 = box.left + box.cell * 4 // 跳过左侧 4 模块静区
	const y0 = box.top + box.cell * 4 // 跳过顶部 4 模块静区
	ctx.fillStyle = '#000000'
	for (let row = 0; row < box.count; row++) {
		for (let col = 0; col < box.count; col++) {
			if (box.qr.isDark(row, col)) {
				ctx.fillRect(x0 + col * box.cell, y0 + row * box.cell, box.cell, box.cell)
			}
		}
	}
}

/**
 * 按纸张尺寸把标签内容画到 canvas 上并取出整张像素
 * @param {Object} canvas 小程序的 canvas 2d 节点
 * @param {Object} payload { rows: [{ label, value } | { divider: true }], qr: '二维码内容' }
 *   rows 按数组顺序自上而下排, { divider: true } 表示这一行画一条横线, 不占文字行高;
 *   qr 不为空时画在右下角: 底边与最后一行文字的底边齐平, 右边留 QR_STYLE.rightMm,
 *   与它纵向重叠的文字行/分割线会自动收窄让位
 * @return {Object} ImageData(尺寸 = getTicketPixelSize(paper))
 * @param {Object} paper 纸张配置, 不传时读系统设置
 */
export const renderTicket = (canvas, payload = {}, paper) => {
	const config = paper || getPaper()
	// 一次取一次纸张配置, 同一张标签内所有 mm -> dot 都用同一套换算
	const dot = value => toDot(value, config)
	const size = getTicketPixelSize(config)
	const padding = dot(TICKET_STYLE.paddingMm)
	const maxWidth = size.width - padding * 2
	const rowHeight = dot(TICKET_STYLE.rowHeightMm)
	const dividerGap = dot(TICKET_STYLE.dividerGapMm)
	canvas.width = size.width
	canvas.height = size.height
	const ctx = canvas.getContext('2d')
	// 背景必须先铺白, 透明像素会被当成黑色打印
	ctx.fillStyle = '#ffffff'
	ctx.fillRect(0, 0, size.width, size.height) //这里画出的背景色就是白色
	//设置文字基线为"顶边"。 默认基线是字母底部（alphabetic），改成 top 后，fillText 的 y 就直接是文字顶边坐标，排版时 y 就是"文字从哪开始"，直观好算。
	ctx.textBaseline = 'top'
	ctx.fillStyle = '#000000' //将画笔颜色改为黑色--后续文字就是黑色

	// 先按流式规则预排一遍: 拿到每行起点和最后一个文字行的位置。
	// 二维码底边要跟最后一行(批号)的文字底边对齐, 而文字避让又依赖二维码位置, 所以分两步做
	const rows = payload.rows || []
	const rowTops = []
	let lastTextTop = padding
	let top = padding
	rows.forEach(row => {
		rowTops.push(top)
		if (!row) {
			return
		}
		if (row.divider) {
			top += dividerGap + TICKET_STYLE.dividerWidth + dividerGap
			return
		}
		lastTextTop = top
		top += rowHeight
	})

	// 二维码: 下边界 = 最后一行文字的文字底边, 右边界 = 纸张宽 - rightMm,
	// 纸张尺寸和行高都不改, 整体仍压在纸张范围内
	const qrBox = payload.qr ? buildQrcodeBox(payload.qr, {
		right: size.width - dot(QR_STYLE.rightMm),
		bottom: lastTextTop + dot(TICKET_STYLE.rowSizeMm)
	}, config) : null
	const qrAvoid = qrBox ? qrBox.block + dot(QR_STYLE.gapMm) : 0
	// 该行纵向范围与二维码有交叠时, 可用宽度要扣掉二维码占位
	const overlapQr = y => !!qrBox && y + rowHeight > qrBox.top && y < qrBox.top + qrBox.block

	// 自上而下逐行排版: 文字行占固定行高, 分割线只占线宽 + 上下留白
	rows.forEach((row, i) => {
		if (!row) {
			return
		}
		const y = rowTops[i]
		const lineWidth = overlapQr(y) ? Math.max(maxWidth - qrAvoid, dot(8)) : maxWidth
		if (row.divider) {
			ctx.fillRect(padding, y + dividerGap, lineWidth, TICKET_STYLE.dividerWidth)
			return
		}
		drawRow(ctx, row, y, padding, lineWidth, config)
	})

	// 文字画完再叠二维码, 保证它始终在最上层
	if (qrBox) {
		drawQrcode(ctx, qrBox)
	}

	return ctx.getImageData(0, 0, size.width, size.height)
}

/*
 * 打印方式(关键): 只认系统设置(utils/printSetting.js), 不再按蓝牙设备名/型号猜
 * - 'tsc': 标签机(TSPL 文本指令) —— 设置项为「标签打印」(默认)
 * - 'esc': 小票机(ESC/POS GS v 0 位图) —— 设置项为「票据打印」
 * 也可用 printTicket(canvas, payload, { mode: 'tsc' }) 单次指定(测试打印用)。
 *
 * 注意: 把 TSPL 的指令发给小票机、或把 ESC/POS 的 GS v 0 发给标签机,
 * 打印机都只会把指令当普通文本吞掉, 表现为"连接正常但一点纸都不动"。
 */
const resolveMode = mode => {
	// 兼容旧的调用口径: 'tsc'/'esc' 直接当指令类型用, 'label'/'ticket' 按设置项语义翻译
	if (mode === 'tsc' || mode === 'esc') {
		return mode
	}
	return (mode || getPrintMode()) === PRINT_MODE_TICKET ? 'esc' : 'tsc'
}

/*
 * 5. 标签机(TSPL)文本版排版 —— 与 demo pages/label/label.js 的 labelTest 完全同一套指令
 *
 * 为什么不走整张位图: 70x70mm @203dpi 的位图约 39KB, 按 20 字节一包要发 1900+ 包,
 * BLE 只要丢一包, 打印机就一直在等剩余的位图字节, 连 PRINT 都执行不到, 现象就是
 * "连纸都不动"; 文本指令一条几十字节, 整张标签不到 1KB, 几十包就发完, 稳定得多。
 *
 * 字库用 TSS24.BF2(简体中文 24x24 GB 码), 文本由 PrinterEncoding 编成 GB18030 字节。
 */
const TSPL_STYLE = {
	padding: 16, // 左右/顶部留白(dot)
	fontDots: 24, // TSS24.BF2 字高(dot)
	rowHeight: 34, // 明细行行高(dot)
	lineWidth: 2, // 分割线粗细(dot)
	lineGap: 8, // 分割线上下留白(dot)
	qrLevel: 'M', // 二维码纠错等级 L/M/Q/H
	qrCell: 4, // 二维码模块边长(dot, 1-10)
	qrGap: 8 // 文字与二维码最小间距(dot)
}

// TSPL 没有 measureText: 中文 24 dot、ASCII 半角 12 dot, 按字符估算宽度
const textWidthDots = (text, size = TSPL_STYLE.fontDots) => {
	let width = 0
	for (const ch of String(text)) {
		width += ch.charCodeAt(0) < 0x80 ? size / 2 : size
	}
	return width
}

// 超宽时截尾加 "...", 保证不挤出纸张宽度
const fitTextDots = (text, maxWidth) => {
	const content = String(text)
	if (textWidthDots(content) <= maxWidth) {
		return content
	}
	let out = content
	while (out.length > 1 && textWidthDots(out + '...') > maxWidth) {
		out = out.slice(0, -1)
	}
	return out + '...'
}

// 二维码边长(dot) = 模块数 x 模块边长, 模块数由内容长度决定
const qrcodeSideDots = content => {
	if (!content) {
		return 0
	}
	const qr = qrcode(0, TSPL_STYLE.qrLevel)
	qr.addData(String(content), 'Byte')
	qr.make()
	return qr.getModuleCount() * TSPL_STYLE.qrCell
}

/**
 * 标签机(TSPL)文本指令打印
 * @param {Object} payload { rows: [{ label, value } | { divider: true }], qr: '二维码内容' }
 * @param {Object} paper 纸张配置, 不传时读系统设置
 */
const printTsplTicket = (payload = {}, paper) => {
	const config = paper || getPaper()
	const width = getTicketPixelSize(config).width
	const rows = payload.rows || []
	const { padding, fontDots, rowHeight, lineWidth, lineGap } = TSPL_STYLE

	// 预排: 记下每行起点与最后一个文字行, 二维码底边要跟最后一行文字底边对齐
	const tops = []
	let top = padding
	let lastTextTop = padding
	rows.forEach(row => {
		tops.push(top)
		if (!row) {
			return
		}
		if (row.divider) {
			top += lineGap + lineWidth + lineGap
			return
		}
		lastTextTop = top
		top += rowHeight
	})

	// 二维码: 右边界留 padding, 底边与最后一行文字底边齐平
	const qrSide = qrcodeSideDots(payload.qr)
	const qrX = width - padding - qrSide
	const qrY = Math.max(padding, lastTextTop + fontDots - qrSide)
	const overlapQr = y => !!qrSide && y + fontDots > qrY && y < qrY + qrSide

	printerAdapter.printTsc(tsc => {
		tsc.setCls() // 同 demo: 先清缓冲区, 避免残留指令影响本张
		tsc.setSize(config.widthMm, config.heightMm)
		tsc.setGap(PAPER_GAP_MM)
		tsc.setCls()

		rows.forEach((row, i) => {
			if (!row) {
				return
			}
			const y = tops[i]
			if (row.divider) {
				tsc.setBar(padding, y + lineGap, width - padding * 2, lineWidth)
				return
			}
			// 与二维码纵向重叠的行要收窄, 给二维码让位
			const maxWidth = overlapQr(y) ? qrX - padding - TSPL_STYLE.qrGap : width - padding * 2
			const label = (row.label || '') + '：'
			const value = row.value == null || row.value === '' ? EMPTY_TEXT : String(row.value)
			tsc.setText(padding, y, 'TSS24.BF2', 0, 1, 1, fitTextDots(label + value, maxWidth))
		})

		if (qrSide) {
			tsc.setQrcode(qrX, qrY, TSPL_STYLE.qrLevel, TSPL_STYLE.qrCell, 'A', payload.qr)
		}
		tsc.setPagePrint() // PRINT 1,1
	}, {
		// 文本指令总量很小, 用 demo 的保守口径(20 字节/包), 稳定优先
		packetSize: 20,
		interval: 20
	})
}

/**
 * 打印一张标签/票据
 * @param {Object} canvas 小程序的 canvas 2d 节点
 * @param {Object} payload 同 renderTicket
 * @param {Object} options { mode: 'label' | 'ticket' | 'tsc' | 'esc', paper: { widthMm, heightMm, dotsPerMm } }
 *   mode 不传时按系统设置; paper 不传时按系统设置
 */
export const printTicket = async (canvas, payload, options = {}) => {
	const paper = options.paper || getPaper()
	const mode = resolveMode(options.mode)
	// 标签机: 走 TSPL 文本指令, 数据量从整张位图 39KB 降到 1KB 以内
	if (mode === 'tsc') {
		return printTsplTicket(payload, paper)
	}
	// 小票机: GS v 0 光栅位图, 与 SDK receipt 页 printPhoto 一致
	if (!canvas || typeof canvas.getContext !== 'function') {
		throw new Error('打印画布未就绪')
	}
	const imageData = renderTicket(canvas, payload, paper)
	const sendBy = sendOptions => printerAdapter.printEsc(esc => {
		esc.init()
		esc.setBitmap(imageData)
		esc.setPrint()
	}, sendOptions)

	const fastOptions = {
		packetSize: TICKET_SEND.packetSize,
		interval: TICKET_SEND.interval
	}
	try {
		return await sendBy(fastOptions)
	} catch (e) {
		if (fastOptions.packetSize <= 20) { //已经是最小包, 直接抛错
			throw e
		}
		// 这台机器扛不住大包: 回落到 20 字节/包重发一次(demo 的保守值)
		return sendBy({
			packetSize: 20,
			interval: 20
		})
	}
}

export default {
	getPaper,
	getTicketPixelSize,
	renderTicket,
	printTicket
}