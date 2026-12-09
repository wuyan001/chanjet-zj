/*
 * 打印机系统设置(只存本地, 无后端)
 *
 * 1) 打印方式: 决定发哪套指令集
 *    - label(标签打印): 标签机, TSPL 文本指令; 默认值, 与项目历史行为一致
 *    - ticket(票据打印): 小票机, ESC/POS GS v 0 位图
 *    指令集发错的表现是"连接正常但一点纸都不动", 所以这里不做任何机型/名称猜测, 只认设置项。
 * 2) 纸张尺寸(mm)与分辨率: 画布像素 = mm x dotsPerMm
 *    - 标签纸宽高都填(默认 70x70);
 *    - 小票机宽度填有效打印宽度(58mm 机填 48), 高度按一张票想用的长度填。
 *
 * 写入统一走 setPrintMode / setPaper, 读取统一走 getPrintMode / getPaper,
 * 页面与打印层都从这里取, 避免两处口径不一致。
 */
const MODE_KEY = 'printer_print_mode'
const PAPER_KEY = 'printer_paper'

export const PRINT_MODE_LABEL = 'label'
export const PRINT_MODE_TICKET = 'ticket'

// 设置页与面板共用这份选项, 文案只写在这里
export const PRINT_MODE_OPTIONS = [{
	value: PRINT_MODE_LABEL,
	label: '标签打印',
	desc: '标签机, 打整张标签纸'
}, {
	value: PRINT_MODE_TICKET,
	label: '票据打印',
	desc: '小票机, 打连续小票纸'
}]

// 纸张默认值: 70x70mm 标签纸 + 203dpi(8 dot/mm)
export const DEFAULT_PAPER = {
	widthMm: 70,
	heightMm: 70,
	dotsPerMm: 8
}

// 常用尺寸一键填充
export const PAPER_PRESETS = [{
	label: '70×70 标签',
	widthMm: 70,
	heightMm: 70
}, {
	label: '48×70 小票',
	widthMm: 48,
	heightMm: 70
}, {
	label: '72×70 小票',
	widthMm: 72,
	heightMm: 70
}]

// 分辨率选项: 只支持常见的 203dpi / 300dpi
export const DPI_OPTIONS = [{
	value: 8,
	label: '203 dpi'
}, {
	value: 12,
	label: '300 dpi'
}]

// 可填范围: 挡住 0/负数/离谱值, 画布宽高为 0 时整条打印链路会直接失败
const PAPER_LIMIT = {
	widthMm: [20, 110],
	heightMm: [20, 150]
}

const toNumber = (value, fallback) => {
	const num = parseFloat(value)
	return isNaN(num) ? fallback : num
}

const clamp = (value, range) => Math.min(range[1], Math.max(range[0], value))

/**
 * 打印方式: 只有明确存过 ticket 才走票据, 未设置/脏数据一律回落标签打印
 */
export const getPrintMode = () => {
	return uni.getStorageSync(MODE_KEY) === PRINT_MODE_TICKET ? PRINT_MODE_TICKET : PRINT_MODE_LABEL
}

export const setPrintMode = (mode) => {
	const target = mode === PRINT_MODE_TICKET ? PRINT_MODE_TICKET : PRINT_MODE_LABEL
	uni.setStorageSync(MODE_KEY, target)
	return target
}

export const getPrintModeText = (mode) => {
	return (mode || getPrintMode()) === PRINT_MODE_TICKET ? '票据打印' : '标签打印'
}

/**
 * 纸张尺寸: 读出来统一过一遍范围校验, 旧版本/手输的脏值不会把画布打成 0
 */
export const getPaper = () => {
	const saved = uni.getStorageSync(PAPER_KEY) || {}
	return {
		widthMm: clamp(toNumber(saved.widthMm, DEFAULT_PAPER.widthMm), PAPER_LIMIT.widthMm),
		heightMm: clamp(toNumber(saved.heightMm, DEFAULT_PAPER.heightMm), PAPER_LIMIT.heightMm),
		dotsPerMm: toNumber(saved.dotsPerMm, DEFAULT_PAPER.dotsPerMm) === 12 ? 12 : 8
	}
}

export const setPaper = (paper = {}) => {
	const current = getPaper()
	const value = {
		widthMm: clamp(toNumber(paper.widthMm, current.widthMm), PAPER_LIMIT.widthMm),
		heightMm: clamp(toNumber(paper.heightMm, current.heightMm), PAPER_LIMIT.heightMm),
		dotsPerMm: toNumber(paper.dotsPerMm, current.dotsPerMm) === 12 ? 12 : 8
	}
	uni.setStorageSync(PAPER_KEY, value)
	return value
}

export const getPaperText = (paper) => {
	const value = paper || getPaper()
	return value.widthMm + '×' + value.heightMm + 'mm'
}
