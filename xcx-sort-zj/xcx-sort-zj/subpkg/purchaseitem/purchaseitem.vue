<template>
	<view class="container">
		<!-- 单据信息 -->
		<view class="card header">
			<view class="head-row">
				<text class="code">单号：{{ order.code }}</text>
				<text class="status" :class="statusInfo.cls">{{ statusInfo.text }}</text>
			</view>

			<view class="row">
				<text class="label">供应商</text>
				<text class="value">{{ order.supplierName }}</text>
			</view>
			<view class="row">
				<text class="label">单据日期</text>
				<text class="value">{{ order.bizDate }}</text>
			</view>
		</view>

		<!-- 品项统计 -->
		<view class="stats-card">
			<view class="stat" v-for="stat in statList" :key="stat.key">
				<text class="stat-num" :class="stat.color">{{ stat.value }}</text>
				<text class="stat-label">{{ stat.label }}</text>
			</view>
		</view>

		<!-- 仪表操作 -->
		<view class="device-card">
			<view class="device-title">仪表操作</view>
			<view class="device-row">
				<view class="device" hover-class="device-hover" @click="openBle">
					<view class="device-icon ico-ble-box">
						<view class="ico-ble">
							<view class="tri tri-top"></view>
							<view class="tri tri-bottom"></view>
						</view>
					</view>
					<view class="device-info">
						<text class="device-name">蓝牙</text>
						<view class="device-status" :class="bleConnected ? 'is-on' : 'is-off'">
							<view class="dot"></view>
							<text>{{ bleConnected ? '已连接' : '未连接' }}</text>
						</view>
					</view>
				</view>
				<view class="device-divider"></view>
				<view class="device" hover-class="device-hover" @click="openPrinter">
					<view class="device-icon ico-printer-box">
						<view class="ico-printer">
							<view class="paper"></view>
							<view class="body"></view>
							<view class="output"></view>
						</view>
					</view>
					<view class="device-info">
						<text class="device-name">打印机</text>
						<view class="device-status" :class="printerConnected ? 'is-on' : 'is-off'">
							<view class="dot"></view>
							<text>{{ printerConnected ? '已连接' : '未连接' }}</text>
							<!-- 当前打印方式: 一眼看出会按标签还是票据打 -->
							<text class="mode-tag" :class="printMode === PRINT_MODE_TICKET ? 'is-ticket' : 'is-label'">{{ printModeText }}</text>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 单据明细 -->
		<view class="section-title">
			<view class="bar"></view>
			<text>单据明细</text>
			<text class="count" v-if="list_items.length">共 {{ list_items.length }} 项</text>
		</view>

		<!-- 明细列表 -->
		<scroll-view scroll-y="true" class="content">
			<view class="item" v-for="item in list_items" :key="item.id" hover-class="item-hover"
				@click="openSorting(item)">
				<view class="item-head">
					<text class="product-name">{{ item.productName }}<text class="product-spec"
							v-if="item.productSpecNo">（{{ item.productSpecNo }}）</text></text>
					<!-- 打印该货品标签:阻止冒泡,避免触发整行的分拣弹窗 -->
					<view class="item-print" hover-class="item-print-hover" @click.stop="handlePrint(item)">
						<view class="ico-print">
							<view class="print-paper"></view>
							<view class="print-body"></view>
							<view class="print-output"></view>
						</view>
					</view>
				</view>
				<view class="qty-box">
					<view class="qty-col">
						<text class="qty-label">订货量</text>
						<view class="qty-value">
							<text class="num">{{ formatQty(item.transQty) }}</text>
						</view>
					</view>
					<view class="qty-col">
						<text class="qty-label">分拣量</text>
						<view class="qty-value">
							<text class="num"
								:class="{ 'is-blue': firstSortQty(item) > 0 }">{{ formatQty(firstSortQty(item)) }}</text>
						</view>
					</view>
					<view class="qty-col">
						<text class="qty-label">单位</text>
						<view class="qty-value">
							<text class="unit-value">{{ item.transUomName || '—' }}</text>
						</view>
					</view>
				</view>

				<!-- 双单位货品:追加第二单位(trans2)的数量行 -->
				<view class="qty-box is-double" v-if="item.hasDoubleUnit">
					<view class="qty-col">
						<text class="qty-label">订货量</text>
						<view class="qty-value">
							<text class="num">{{ formatQty(item.trans2Qty) }}</text>
						</view>
					</view>
					<view class="qty-col">
						<text class="qty-label">分拣量</text>
						<view class="qty-value">
							<text class="num"
								:class="{ 'is-blue': secondSortQty(item) > 0 }">{{ formatQty(secondSortQty(item)) }}</text>
						</view>
					</view>
					<view class="qty-col">
						<text class="qty-label">单位</text>
						<view class="qty-value">
							<text class="unit-value">{{ item.trans2UomName || '—' }}</text>
						</view>
					</view>
				</view>
			</view>

			<view class="empty" v-if="!list_items.length">暂无明细</view>
		</scroll-view>

		<!-- 分拣量输入弹窗:结构与配色对齐 weigh-dialog,宽度一致 -->
		<uni-popup ref="sortingPopup" type="center" :is-mask-click="false">
			<view class="sorting-dialog">
				<view class="sorting-body">
					<view class="sorting-row">
						<text class="sorting-label">商　　品：</text>
						<text class="sorting-name">{{ clickItem.productName }}</text>
					</view>
					<view class="sorting-row">
						<text class="sorting-label">数　　量</text>
						<view class="sorting-input">
							<input class="sorting-input-el" type="digit" v-model="inputValue" placeholder="请输入分拣量"
								placeholder-class="sorting-input-ph" focus />
						</view>
						<text class="sorting-unit">{{ clickItem.transUomName }}</text>
					</view>
				</view>
				<view class="sorting-footer">
					<view class="btn cancel" hover-class="btn-hover" @click="closeSorting">取消</view>
					<view class="btn confirm" hover-class="btn-hover" @click="confirmSorting">确定</view>
				</view>
			</view>
		</uni-popup>

		<!-- 称重弹窗:重量与设备单独传入,商品信息(名称/单位/是否双单位)由 weighInfo 对象传入;
			确定时回传重量,双单位货品同时回传数量与单件皮重 -->
		<weigh-dialog v-model="weighVisible" :weight="weightData" :device="bleConnectDevice" :info="weighInfo"
			@confirm="confirmWeigh"></weigh-dialog>

		<!-- 蓝牙连接面板 -->
		<ble-pop v-model="bleVisible" @onweightAttrs="onBleAttrs" @onweightData="onweightData"></ble-pop>

		<!-- 打印机连接面板 -->
		<printer-ble-pop v-model="printerVisible" @change="onPrinterChange"
			@mode-change="onModeChange"></printer-ble-pop>

		<!-- 标签打印画布:离屏渲染,宽高由纸张 mm 换算,打印时取整张像素 -->
		<canvas type="2d" id="printCanvas" class="print-canvas" :style="printCanvasStyle"></canvas>
	</view>
</template>

<script setup>
	import { computed, ref } from 'vue'
	import { onLoad, onPullDownRefresh, onShow } from '@dcloudio/uni-app'
	import { getConnectdevices } from "@/utils/BleAdapter.js"
	import * as printerAdapter from '@/utils/PrinterAdapter.js'
	import { printTicket, getTicketPixelSize } from '@/utils/printer/PrinterTicket.js'
	import { getPrintMode, getPrintModeText, getPaper, PRINT_MODE_TICKET } from '@/utils/printSetting.js'
	import { timeformate, isWeigh as isWeighUnit } from "@/utils/commonutils.js"
	const orderId = ref(-1)
	const order = ref({})
	const list_items = ref([])

	onLoad((options) => {
		orderId.value = options.orderId
		requestDetail()
		updateBLeInfo()
		updatePrinterInfo()
	})

	const updateBLeInfo = async () => {
		const connectDevice = await getConnectdevices()
		if (connectDevice) {
			onBleAttrs(connectDevice)
		}
	}

	//打印机连接状态:模块单例里可能已连着打印机,进入页面时同步
	const updatePrinterInfo = () => {
		printerConnected.value = printerAdapter.isConnected()
	}
	const requestDetail = async (cb) => {
		try {
			const { data } = await uni.$http.get("xcx/purchase/getById?orderId=" + orderId.value)
			order.value = data.data || {}
			list_items.value = (data.data?.list_items || [])
			uni.setNavigationBarTitle({
				title: order.value.code || '单据明细'
			})
		} catch (e) {
			order.value = {}
			list_items.value = []
		} finally {
			cb && cb()
		}
	}

	const toQty = (val) => {
		const num = parseFloat(val)
		return isNaN(num) ? 0 : num
	}



	// 明细分拣状态:分拣量达到订货量为已分拣,为0为未分拣,其余为分拣中
	const itemState = (item) => {
		if (item.finishTime) {
			return 'done'
		} else {
			return 'undo'
		}
	}

	const statistics = computed(() => {
		const stat = { total: list_items.value.length, done: 0, doing: 0, undo: 0 }
		list_items.value.forEach(item => {
			const state = itemState(item)
			if (state === 'done') {
				stat.done++
			} else if (state === 'doing') {
				stat.doing++
			} else {
				stat.undo++
			}
		})
		return stat
	})

	// 单据整体状态
	const statusInfo = computed(() => {
		const { total, done, undo } = statistics.value
		if (total === 0) return { text: '—', cls: 'status-wait' }
		if (done === total) return { text: '已分拣', cls: 'status-done' }
		if (undo === total) return { text: '未分拣', cls: 'status-wait' }
		return { text: '分拣中', cls: 'status-doing' }
	})

	// 统计卡片展示项
	const statList = computed(() => [
		{ key: 'total', label: '总品项', value: statistics.value.total, color: 'c-total' },
		{ key: 'done', label: '已分拣', value: statistics.value.done, color: 'c-done' },
		{ key: 'undo', label: '未分拣', value: statistics.value.undo, color: 'c-undo' }
	])

	const formatQty = (val) => {
		const num = parseFloat(val) || 0
		return Number.isInteger(num) ? num : num.toFixed(2)
	}

	// 第二单位的分拣量:第一单位是称重单位时取实际重量,否则取实际数量
	const secondSortQty = item => isWeighUnit(item.trans2UomName) ? item.actualWeight : item.actualQuantity
	const firstSortQty = item => isWeighUnit(item.transUomName) ? item.actualWeight : item.actualQuantity

	const sortingPopup = ref(null)
	const weighVisible = ref(false)
	const clickItem = ref({})
	const inputValue = ref('')

	// 称重弹窗的重量单位:取双单位中属于称重单位(含 g / 斤)的那一个,都取不到时默认 kg
	const weighUnit = computed(() => {
		const item = clickItem.value || {}
		if (isWeighUnit(item.transUomName)) {
			return item.transUomName
		}
		if (isWeighUnit(item.trans2UomName)) {
			return item.trans2UomName
		}
		return 'kg'
	})

	// 称重弹窗的商品信息:单独构建,只取组件需要的字段,不把整个货品对象透传给组件
	// quantity/tareWeight 为已填的实收数量与单件皮重,组件有值时回填为输入框默认值
	const weighInfo = computed(() => {
		const item = clickItem.value || {}
		return {
			productName: item.productName || '',
			unit: weighUnit.value,
			hasDoubleUnit: !!item.hasDoubleUnit,
			quantity: item.actualQuantity,
			tareWeight: item.singleTareWeight
		}
	})

	// 点击货品行:称重货品取仪表重量,非称重货品手动输入分拣量
	const openSorting = (item) => {
		clickItem.value = item
		if (item.isWeigh) { //称重货品--先校验电子秤连接状态,再弹窗展示仪表实时重量
			if (!bleConnected.value) {
				return uni.$showMsg('请先连接电子秤')
			}
			weighVisible.value = true
			return
		}
		if (item.finishTime) { //已分拣--使用分拣量
			inputValue.value = formatQty(item.actualQuantity)
		} else {
			inputValue.value = formatQty(item.quantity) //还没分拣--使用订单量
		}
		sortingPopup.value.open()
	}

	const closeSorting = () => {
		sortingPopup.value.close()
	}

	//提交分拣量并回写明细,成功时执行传入的关闭弹窗回调
	//按货品类型回写:双单位写重量+数量(+单件皮重),称重货品写 actualWeight,其余写 actualQuantity
	const saveItem = async (val, onSuccess, qty, tare) => {
		const actualQuantity_pre = clickItem.value.actualQuantity
		const actualWeight_pre = clickItem.value.actualWeight
		const singleTareWeight_pre = clickItem.value.singleTareWeight
		if (clickItem.value.hasDoubleUnit) {
			clickItem.value.actualWeight = val
			//数量未回传时(如双单位非称重货品手动输入分拣量)仍作为数量写入
			clickItem.value.actualQuantity = qty === undefined ? val : qty
			//单件皮重未回传时保持原值
			if (tare !== undefined) {
				clickItem.value.singleTareWeight = tare
			}
		} else if (clickItem.value.isWeigh) {
			clickItem.value.actualWeight = val
		} else {
			clickItem.value.actualQuantity = val
		}

		//生成一个批号--服务端生成--然后返回来




		//进行网络提交
		const { data } = await uni.$http.post("xcx/purchase/saveItem", clickItem.value)
		if (data.code == 200) {
			uni.$showMsg('已更新')
			//需验证
			clickItem.value.finishTime = timeformate()
			clickItem.value.lotNo = data.data //服务端生成批号--然后返回来了
			onSuccess && onSuccess()
			//保存成功后自动打印标签,不再弹窗确认
			doPrint(clickItem.value, true)
		} else {
			clickItem.value.actualQuantity = actualQuantity_pre
			clickItem.value.actualWeight = actualWeight_pre
			clickItem.value.singleTareWeight = singleTareWeight_pre
			uni.$showMsg(data.msg)
		}
	}

	const confirmSorting = async () => {
		const val = parseFloat(inputValue.value)
		if (isNaN(val) || val < 0) {
			return uni.$showMsg('请输入正确的分拣量')
		}
		saveItem(val, () => sortingPopup.value.close())
	}

	//称重确认:回传重量作为分拣量,双单位时同时回传手动输入的数量与单件皮重
	const confirmWeigh = (val, qty, tare) => {
		if (isNaN(val) || val <= 0) {
			return uni.$showMsg('请将货品放置到秤上称重')
		}
		saveItem(val, () => {
			weighVisible.value = false
		}, qty, tare)
	}

	// 仪表操作:蓝牙/打印机连接状态
	const bleVisible = ref(false)
	const bleConnected = ref(false)
	const bleConnectDevice = ref()
	const printerVisible = ref(false)
	const printerConnected = ref(false)

	// 打印方式与纸张尺寸: 统一读系统设置(utils/printSetting.js), 不再按设备型号猜
	// 用 ref 存一份, 才能让隐藏 canvas 的尺寸在切换后跟着变
	const printMode = ref(getPrintMode())
	const paper = ref(getPaper())
	const printModeText = computed(() => getPrintModeText(printMode.value))

	const refreshPrintSetting = () => {
		printMode.value = getPrintMode()
		paper.value = getPaper()
	}

	// 从系统设置页返回/切页回来时重新同步, 避免页面内还是旧设置
	onShow(() => {
		refreshPrintSetting()
	})

	// 打印机面板内快捷切换打印方式时同步到本页
	const onModeChange = (mode) => {
		printMode.value = mode
	}

	//指标
	const weightData = ref('0.00')
	const isStable = ref(false)
	const openBle = () => {
		bleVisible.value = true
	}

	// ble-pop 连接/断开时回调,null 表示已断开
	const onBleAttrs = (connect_ble) => {
		if (connect_ble == null) { //连接断开了
			bleConnectDevice.value = null
			bleConnected.value = false
		} else {
			bleConnectDevice.value = connect_ble
			bleConnected.value = true
		}
	}
	const onweightData = (weightData_, isStable_, isZero_, isPeel_) => {
		isStable.value = isStable_
		weightData.value = weightData_
	}



	const openPrinter = () => {
		printerVisible.value = true
	}

	// printer-ble-pop 连接/断开时回调,null 表示已断开
	const onPrinterChange = (device) => {
		printerConnected.value = !!device
	}

	// 画布显示尺寸跟纸张(mm)换算出来的像素一致, 避免画布被拉伸
	const printCanvasStyle = computed(() => {
		const size = getTicketPixelSize(paper.value)
		return {
			width: size.width + 'px',
			height: size.height + 'px'
		}
	})

	// 取页面里隐藏的 canvas 2d 节点(bitmap 打印需要画布像素)
	const getPrintCanvas = () => new Promise((resolve, reject) => {
		uni.createSelectorQuery()
			.select('#printCanvas')
			.fields({
				node: true,
				size: true
			})
			.exec(res => {
				const node = res && res[0] && res[0].node
				if (node) {
					resolve(node)
				} else {
					reject(new Error('打印画布未就绪'))
				}
			})
	})

	// 标签内容(70x70mm, 自上而下):大货日期/单据编号/供应商/仓库 -> 分割线 -> 存货名称/规格型号/件数/实收重量/毛重/批号
	// 后续要自定义打印内容, 只改这里即可; 字段名与后端 OrderItemPurchase / OrderPurchase 一致
	const buildTicketPayload = (item) => {
		const doc = order.value || {}
		//称重单位:取双单位里属于称重单位(含 g/斤)的那个,取不到时默认 kg
		const weightUnit = isWeighUnit(item.transUomName) ? item.transUomName :
			(isWeighUnit(item.trans2UomName) ? item.trans2UomName : 'kg')
		//件数单位:取非称重单位,取不到时退回主单位
		const countUnit = !isWeighUnit(item.transUomName) ? item.transUomName : (item.trans2UomName || '')
		const withUnit = (val, unit) => {
			const num = formatQty(val)
			return unit ? num + ' ' + unit : String(num)
		}
		//重量为空时打横杠, 不要把0当成真实称重结果
		const hasWeight = item.actualWeight !== null && item.actualWeight !== undefined && item.actualWeight !== ''
		const grossWeight = toQty(item.actualWeight)
		//实收重量 = 毛重 - 件数 x 单件皮重
		const netWeight = grossWeight - toQty(item.actualQuantity) * toQty(item.singleTareWeight)
		//到货件数文案: "件数"行和二维码共用同一份, 避免两处口径不一致
		const countText = withUnit(item.actualQuantity, countUnit)

		const qrText = uni.$http.baseUrl + "xcx/purchase/getItemContentFromQr?itemId=" + item.id


		return {
			//二维码内容 = 到货件数, 固定打在纸张右下角, 不占用上面的文字行
			qr: qrText,
			rows: [{
				label: '到货日期',
				value: item.bizDate || doc.bizDate || ''
			}, {
				label: '单据编号',
				value: doc.code || ''
			}, {
				label: '供应商',
				value: item.supplierName || doc.supplierName || ''
			}, {
				label: '仓库',
				value: item.warehouseName || doc.warehouseName || ''
			}, {
				divider: true // 业务信息与货品信息之间的分割线
			}, {
				label: '存货名称',
				value: item.productName || ''
			}, {
				label: '规格型号',
				value: item.productSpecNo || ''
			}, {
				label: '件数',
				value: countText
			}, {
				label: '实收重量',
				value: hasWeight ? withUnit(netWeight, weightUnit) : ''
			}, {
				label: '毛重',
				value: hasWeight ? withUnit(grossWeight, weightUnit) : ''
			}, {
				label: '批号',
				value: item.lotNo || ''
			}]
		}
	}

	// 执行打印:校验打印机连接 -> 画布渲染 bitmap -> 分包发送
	// autoPrint 为 true 表示是保存后的自动打印,未连接时只提示,不打开连接面板
	const doPrint = async (item, autoPrint = false) => {
		if (!printerAdapter.isConnected()) {
			if (!autoPrint) { //手动打印:顺手打开连接面板
				printerVisible.value = true
			}
			return uni.$showMsg('打印机未连接,请先连接打印机')
		}
		//整张位图数据量大, 发送需要几秒, 期间用 loading 挡住重复点击
		uni.showLoading({
			title: '打印中...',
			mask: true
		})
		let error = null
		try {
			const canvas = await getPrintCanvas()
			// 显式传当前设置: 模式与纸张都以本页同步到的值为准
			await printTicket(canvas, buildTicketPayload(item), {
				mode: printMode.value,
				paper: paper.value
			})
		} catch (e) {
			error = e
		}
		//先关 loading 再提示, 否则 hideLoading 会把 toast 一起关掉
		uni.hideLoading()
		uni.$showMsg(error ? (error.message || '打印失败') : '已发送打印')
	}

	// 点击打印图标打印货品标签:先弹窗确认,确认后再打印
	const handlePrint = (item) => {
		// 文案跟随打印方式: 标签打印叫标签, 票据打印叫票据
		const docName = printMode.value === PRINT_MODE_TICKET ? '票据' : '标签'
		uni.showModal({
			title: '提示',
			content: '是否打印「' + item.productName + '」的' + docName + '?',
			confirmText: '打印',
			success: res => {
				if (res.confirm) {
					doPrint(item)
				}
			}
		})
	}

	onPullDownRefresh(() => {
		requestDetail(() => uni.stopPullDownRefresh())
	})
</script>

<style lang="scss">
	page {
		background-color: #f5f6f8;
	}

	/* 标签打印用的离屏画布:宽高由 PrinterTicket 的纸张尺寸(mm)换算后绑定到 style */
	.print-canvas {
		position: fixed;
		left: -9999px;
		top: 0;
		pointer-events: none;
	}

	.container {
		display: flex;
		flex-direction: column;
		box-sizing: border-box;
		height: 100vh;
		background-color: #f5f6f8;

		.card {
			flex-shrink: 0;
			margin: 10px 12px 0;
			padding: 9px 12px;
			border-radius: 12px;
			background-color: #ffffff;
			box-shadow: 0 2px 10px rgba(17, 24, 39, 0.05);
		}

		.row {
			display: flex;
			align-items: center;
			margin-top: 3px;
			line-height: 18px;
		}

		.label {
			font-size: 11px;
			color: #9aa1ab;
		}

		.value {
			margin-left: 6px;
			font-size: 12px;
			color: #2b2f33;
			word-break: break-all;
		}

		/* 单据信息 */
		.header {
			.head-row {
				display: flex;
				align-items: center;
				padding-bottom: 6px;
				border-bottom: 1px dashed #eef0f2;

				.code {
					flex: 1;
					margin-right: 8px;
					overflow: hidden;
					white-space: nowrap;
					text-overflow: ellipsis;
					font-size: 14px;
					font-weight: 600;
					color: #1f2328;
				}

				.status {
					flex-shrink: 0;
					padding: 1px 7px;
					border-radius: 9px;
					font-size: 10px;
				}

				.status-done {
					color: #24a35a;
					background-color: #e8f8ee;
				}

				.status-doing {
					color: #f7941e;
					background-color: #fff3e2;
				}

				.status-wait {
					color: #9aa1ab;
					background-color: #f2f3f5;
				}
			}

			.row {
				margin-top: 4px;
			}
		}

		/* 品项统计 */
		.stats-card {
			display: flex;
			flex-shrink: 0;
			margin: 10px 12px 0;
			padding: 8px 0;
			border-radius: 12px;
			background-color: #ffffff;
			box-shadow: 0 2px 10px rgba(17, 24, 39, 0.05);

			.stat {
				display: flex;
				flex-direction: column;
				align-items: center;
				flex: 1;

				&:not(:first-child) {
					border-left: 1px solid #f2f3f5;
				}

				.stat-num {
					font-size: 18px;
					font-weight: 700;
					line-height: 24px;
				}

				.stat-label {
					margin-top: 1px;
					font-size: 11px;
					color: #9aa1ab;
				}

				.c-total {
					color: #2b2f33;
				}

				.c-done {
					color: #24a35a;
				}

				.c-undo {
					color: #f7941e;
				}
			}
		}

		/* 分区标题 */
		.section-title {
			display: flex;
			align-items: center;
			flex-shrink: 0;
			margin: 10px 12px 6px;
			font-size: 13px;
			font-weight: 600;
			color: #2b2f33;

			.bar {
				width: 3px;
				height: 12px;
				margin-right: 6px;
				border-radius: 2px;
				background-color: #f7941e;
			}

			.count {
				margin-left: auto;
				font-size: 11px;
				font-weight: 400;
				color: #9aa1ab;
			}
		}

		/* 仪表操作 */
		.device-card {
			flex-shrink: 0;
			margin: 10px 12px 0;
			padding: 8px 12px 9px;
			border-radius: 12px;
			background-color: #ffffff;
			box-shadow: 0 2px 10px rgba(17, 24, 39, 0.05);

			.device-title {
				font-size: 11px;
				color: #9aa1ab;
			}

			.device-row {
				display: flex;
				align-items: center;
				margin-top: 6px;

				.device-divider {
					width: 1px;
					height: 26px;
					margin: 0 10px;
					background-color: #f2f3f5;
				}

				.device {
					display: flex;
					align-items: center;
					flex: 1;

					&.device-hover {
						opacity: 0.6;
					}

					.device-icon {
						display: flex;
						align-items: center;
						justify-content: center;
						width: 30px;
						height: 30px;
						border-radius: 50%;

						&.ico-ble-box {
							background-color: #eef2ff;
						}

						&.ico-printer-box {
							background-color: #fff3e2;
						}
					}

					.device-info {
						margin-left: 8px;

						.device-name {
							display: block;
							font-size: 13px;
							font-weight: 600;
							color: #1f2328;
						}

						.device-status {
							display: flex;
							align-items: center;
							margin-top: 1px;
							font-size: 11px;

							.dot {
								width: 5px;
								height: 5px;
								margin-right: 4px;
								border-radius: 50%;
							}

							/* 当前打印方式: 标签蓝/票据橙, 不靠文字读也不会看错 */
							.mode-tag {
								margin-left: 5px;
								padding: 0 4px;
								border-radius: 4px;
								font-size: 10px;
								line-height: 14px;

								&.is-label {
									color: #2f6bff;
									background-color: #eef2ff;
								}

								&.is-ticket {
									color: #f7941e;
									background-color: #fff3e2;
								}
							}

							&.is-on {
								color: #24a35a;

								.dot {
									background-color: #24a35a;
								}
							}

							&.is-off {
								color: #9aa1ab;

								.dot {
									background-color: #9aa1ab;
								}
							}
						}
					}
				}
			}
		}

		/* 蓝牙图标:两个直角三角形共用竖直边 */
		.ico-ble {
			position: relative;
			width: 9px;
			height: 14px;

			.tri {
				position: absolute;
				left: 0;
				width: 0;
				height: 0;
				border-left: 9px solid #2f6bff;
				border-top: 7px solid transparent;
			}

			.tri-top {
				top: 0;
			}

			.tri-bottom {
				bottom: 0;
				transform: scaleY(-1);
			}
		}

		/* 打印机图标 */
		.ico-printer {
			position: relative;
			width: 18px;
			height: 16px;

			.paper {
				position: absolute;
				left: 4px;
				top: 0;
				box-sizing: border-box;
				width: 10px;
				height: 6px;
				border: 2px solid #f7941e;
				border-bottom: none;
				border-radius: 2px 2px 0 0;
			}

			.body {
				position: absolute;
				left: 0;
				top: 5px;
				box-sizing: border-box;
				width: 18px;
				height: 7px;
				border: 2px solid #f7941e;
				border-radius: 2px;
			}

			.output {
				position: absolute;
				left: 4px;
				top: 11px;
				box-sizing: border-box;
				width: 10px;
				height: 5px;
				border: 2px solid #f7941e;
				border-top: none;
				border-radius: 0 0 2px 2px;
			}
		}

		.content {
			flex: 1;
			height: 0;
			box-sizing: border-box;
			/* 底部留白:最后一个货品卡片不贴近页面底边 */
			padding: 0 12px 12px;
			overflow: hidden;

			.item {
				padding: 9px 12px;
				margin-bottom: 8px;
				border-radius: 10px;
				background-color: #ffffff;
				box-shadow: 0 2px 10px rgba(17, 24, 39, 0.05);

				&.item-hover {
					opacity: 0.85;
				}

				.item-head {
					display: flex;
					align-items: center;
					padding-bottom: 6px;
					border-bottom: 1px dashed #eef0f2;

					/* 货品名称:列表中的主信息,加大加粗并沿用绿色主色,与称重弹窗内的商品名保持一致 */
					.product-name {
						flex: 1;
						margin-right: 8px;
						overflow: hidden;
						white-space: nowrap;
						text-overflow: ellipsis;
						font-size: 16px;
						font-weight: 700;
						line-height: 22px;
						color: #24a35a;

						/* 规格:紧跟在名称后的括注,字体次要,不影响名称主视觉 */
						.product-spec {
							font-size: 12px;
							font-weight: 400;
							color: #8a9099;
						}
					}

					/* 行尾打印按钮 */
					.item-print {
						display: flex;
						flex-shrink: 0;
						align-items: center;
						justify-content: center;
						width: 26px;
						height: 22px;
						margin-left: 8px;
						border-radius: 6px;
						background-color: #fff3e2;

						&.item-print-hover {
							opacity: 0.6;
						}

						.ico-print {
							position: relative;
							width: 18px;
							height: 17px;

							.print-paper {
								position: absolute;
								left: 4px;
								top: 0;
								width: 10px;
								height: 6px;
								border-radius: 1px;
								background-color: #f7941e;
							}

							.print-body {
								position: absolute;
								left: 0;
								top: 5px;
								width: 18px;
								height: 8px;
								border-radius: 2px;
								background-color: #f7941e;
							}

							.print-output {
								position: absolute;
								left: 3px;
								top: 11px;
								box-sizing: border-box;
								width: 12px;
								height: 6px;
								background-color: #fff3e2;
								border-bottom: 2px solid #f7941e;
							}
						}
					}
				}

				.qty-box {
					display: flex;
					margin-top: 6px;
					padding-top: 2px;

					/* 双单位货品第二单位行:虚线上分隔 */
					&.is-double {
						margin-top: 8px;
						padding-top: 8px;
						border-top: 1px dashed #eef0f2;
					}

					.qty-col {
						display: flex;
						flex-direction: column;
						align-items: center;
						flex: 1;

						&:not(:first-child) {
							border-left: 1px dashed #eef0f2;
						}

						.qty-label {
							font-size: 10px;
							color: #9aa1ab;
						}

						.qty-value {
							margin-top: 2px;

							.num {
								font-size: 15px;
								font-weight: 700;
								color: #2b2f33;

								&.is-blue {
									color: #2f6bff;
								}

								&.is-green {
									color: #24a35a;
								}
							}

							.unit-value {
								font-size: 13px;
								font-weight: 600;
								color: #2b2f33;
							}
						}
					}
				}
			}

			.empty {
				padding: 40px 0;
				text-align: center;
				font-size: 13px;
				color: #9aa1ab;
			}
		}

		/* 分拣量输入弹窗:宽度与 weigh-dialog 一致,标签/商品名/输入框配色也对齐 */
		.sorting-dialog {
			width: 94vw;
			/* 大屏/平板上避免弹窗被拉得过宽 */
			max-width: 520px;
			border-radius: 14px;
			overflow: hidden;
			background-color: #ffffff;

			.sorting-body {
				padding: 18px 16px 16px;
			}

			.sorting-row {
				display: flex;
				align-items: center;

				&:not(:first-child) {
					margin-top: 12px;
				}
			}

			.sorting-label {
				flex-shrink: 0;
				font-size: 15px;
				font-weight: 600;
				color: #1f2328;
			}

			.sorting-name {
				flex: 1;
				overflow: hidden;
				white-space: nowrap;
				text-overflow: ellipsis;
				font-size: 15px;
				font-weight: 600;
				color: #24a35a;
			}

			.sorting-input {
				display: flex;
				align-items: center;
				justify-content: center;
				flex: 1;
				height: 42px;
				margin-left: 8px;
				border-radius: 8px;
				background-color: #f7f8fa;

				.sorting-input-el {
					box-sizing: border-box;
					flex: 1;
					width: 100%;
					height: 42px;
					padding: 0 8px;
					text-align: center;
					font-size: 18px;
					font-weight: 600;
					color: #1f2328;
				}

				.sorting-input-ph {
					font-size: 13px;
					font-weight: 400;
					color: #9aa1ab;
				}
			}

			.sorting-unit {
				flex-shrink: 0;
				min-width: 30px;
				margin-left: 6px;
				font-size: 13px;
				color: #9aa1ab;
			}

			.sorting-footer {
				display: flex;
				border-top: 1px solid #f2f3f5;

				.btn {
					flex: 1;
					padding: 12px 0;
					text-align: center;
					font-size: 14px;

					&.cancel {
						border-right: 1px solid #f2f3f5;
						color: #8a9099;
					}

					&.confirm {
						font-weight: 600;
						color: #24a35a;
					}

					&.btn-hover {
						opacity: 0.6;
					}
				}
			}
		}
	}
</style>