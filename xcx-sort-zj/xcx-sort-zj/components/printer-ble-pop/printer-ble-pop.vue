<template>
	<view class="printer-mask" v-show="visible" @click="closePop"></view>

	<view class="printer-pop" :class="{ 'is-show': visible }">
		<view class="printer-head">
			<view class="head-btn" hover-class="head-btn-hover" @click="refresh">
				<uni-icons type="refreshempty" size="22" color="#ffffff"></uni-icons>
			</view>
			<text class="head-title">请选择打印机</text>
			<view class="head-btn" hover-class="head-btn-hover" @click="closePop">
				<uni-icons type="closeempty" size="22" color="#ffffff"></uni-icons>
			</view>
		</view>

		<!-- 打印方式快捷切换: 与系统设置共用同一份本地配置, 点一下即时保存并生效 -->
		<view class="printer-mode">
			<text class="mode-label">打印方式</text>
			<view class="mode-switch">
				<view class="mode-item" v-for="item in modeOptions" :key="item.value"
					:class="{ 'is-active': printMode === item.value }" hover-class="mode-item-hover"
					@click="selectMode(item.value)">{{ item.label }}</view>
			</view>
		</view>

		<scroll-view scroll-y="true" class="printer-list">
			<view class="printer-item" v-for="item in listDevices" :key="item.deviceId" hover-class="printer-item-hover"
				@click="handleClick(item)">
				<view class="item-left">
					<view class="ico-printer">
						<view class="paper"></view>
						<view class="body"></view>
						<view class="output"></view>
					</view>
					<text class="item-name" :class="{ 'is-active': isCurrent(item) }">{{ item.name }}</text>
				</view>
				<view class="item-right">
					<text class="item-status" :class="statusClass(item)">{{ statusText(item) }}</text>
				</view>
			</view>

			<view class="printer-empty" v-if="!listDevices.length">
				{{ scanning ? '正在搜索打印机...' : '未搜索到打印机,仅显示 GP- 开头的设备' }}
			</view>
		</scroll-view>
	</view>
</template>

<script setup>
	import { computed, ref, watch, onBeforeUnmount } from 'vue'
	import * as printerAdapter from '@/utils/PrinterAdapter.js'
	import { PRINT_MODE_OPTIONS, getPrintMode, setPrintMode, getPrintModeText } from '@/utils/printSetting.js'

	/*
	 * 蓝牙打印机连接面板
	 * - 打开即初始化蓝牙适配器并搜索打印机, 点击条目连接, 再次点击已连接条目可断开;
	 * - 连接状态由 utils/PrinterAdapter.js 的模块单例维护, 组件只做 UI 转发,
	 *   卸载时仅取消订阅与停止搜索, 不会断开打印机;
	 * - 打印能力不在此组件内: 连接成功后调用 PrinterAdapter 的 printEsc / printTsc 即可打印。
	 * - 打印方式(标签/票据)在这里快捷切换, 与系统设置页共用 utils/printSetting.js 的本地配置。
	 */
	const props = defineProps({
		modelValue: {
			type: Boolean,
			default: false
		},
		// 连接成功后是否自动收起面板
		autoClose: {
			type: Boolean,
			default: true
		},
		// 单次搜索时长(ms)
		duration: {
			type: Number,
			default: 10000
		}
	})
	const emits = defineEmits(['update:modelValue', 'change', 'connected', 'disconnected', 'status', 'mode-change'])

	const visible = ref(false)
	const devices = ref([])
	const scanning = ref(false)
	const connectedDevice = ref(null)
	const connectingId = ref('')
	const failedId = ref('')

	// 打印方式: 进入面板时从本地配置同步, 切换后立即保存并通知页面
	const modeOptions = PRINT_MODE_OPTIONS
	const printMode = ref(getPrintMode())

	const selectMode = (mode) => {
		if (printMode.value === mode) {
			return
		}
		printMode.value = setPrintMode(mode)
		emits('mode-change', printMode.value)
		uni.showToast({
			title: '已切换为' + getPrintModeText(printMode.value),
			icon: 'none'
		})
	}

	const isCurrent = item => !!(connectedDevice.value && connectedDevice.value.deviceId === item.deviceId)

	const statusText = item => {
		if (isCurrent(item)) {
			return '已连接'
		}
		if (connectingId.value === item.deviceId) {
			return '连接中'
		}
		if (failedId.value === item.deviceId) {
			return '连接失败'
		}
		return '未连接'
	}

	const statusClass = item => ({
		'is-on': isCurrent(item),
		'is-ing': connectingId.value === item.deviceId,
		'is-error': failedId.value === item.deviceId
	})

	// 已连接的打印机也要作为列表项展示: 搜索尚未发现它时插到首位,
	// 已在搜索结果里则复用该条目(用连接中的名称补全)并提到首位
	const listDevices = computed(() => {
		const connected = connectedDevice.value
		const list = devices.value.slice()
		if (!connected) {
			return list
		}
		const index = list.findIndex(item => item.deviceId === connected.deviceId)
		if (index === -1) {
			return [{
				deviceId: connected.deviceId,
				name: connected.name || '打印机'
			}].concat(list)
		}
		const current = Object.assign({}, list[index], {
			name: connected.name || list[index].name
		})
		list.splice(index, 1)
		return [current].concat(list)
	})

	const syncState = state => {
		devices.value = (state.devices || []).slice()
		scanning.value = !!state.scanning
		connectedDevice.value = state.device
	}

	const onDevices = list => {
		devices.value = (list || []).slice()
	}

	const onScan = value => {
		scanning.value = value
	}

	const onChange = device => {
		// 只有用户主动点击后才自动收起, 重新进入页面恢复已连接状态时不打断面板
		const fromConnecting = !!connectingId.value
		connectingId.value = ''
		connectedDevice.value = device
		if (device) {
			emits('change', device)
			emits('connected', device)
			if (fromConnecting && props.autoClose) {
				closePop()
			}
		} else {
			emits('change', null)
			emits('disconnected')
		}
	}

	const onStatus = status => {
		emits('status', status)
	}

	printerAdapter.on('devices', onDevices)
	printerAdapter.on('scan', onScan)
	printerAdapter.on('change', onChange)
	printerAdapter.on('status', onStatus)

	const refresh = () => {
		failedId.value = ''
		printerAdapter.startDiscovery({
			duration: props.duration
		}).catch(() => {})
	}

	const open = () => {
		visible.value = true
		printMode.value = getPrintMode()
		syncState(printerAdapter.getState())
		refresh()
	}

	const closePop = () => {
		visible.value = false
		emits('update:modelValue', false)
		printerAdapter.stopDiscovery()
	}

	watch(() => props.modelValue, val => {
		visible.value = val
		if (val) {
			// 从系统设置页返回后可能已改过方式, 每次打开都重新同步
			printMode.value = getPrintMode()
			syncState(printerAdapter.getState())
			refresh()
		} else {
			printerAdapter.stopDiscovery()
		}
	}, {
		immediate: true
	})

	const handleClick = item => {
		if (connectingId.value) {
			return
		}
		if (isCurrent(item)) { // 已连接: 二次点击询问是否断开
			uni.showModal({
				title: '提示',
				content: '是否断开当前打印机?',
				success: res => {
					if (res.confirm) {
						printerAdapter.disconnect()
					}
				}
			})
			return
		}
		connectingId.value = item.deviceId
		failedId.value = ''
		printerAdapter.connect(item).then(() => {
			uni.showToast({
				title: '连接成功',
				icon: 'none'
			})
		}).catch(() => {
			failedId.value = item.deviceId
			connectingId.value = ''
		})
	}

	onBeforeUnmount(() => {
		printerAdapter.off('devices', onDevices)
		printerAdapter.off('scan', onScan)
		printerAdapter.off('change', onChange)
		printerAdapter.off('status', onStatus)
		printerAdapter.stopDiscovery()
	})

	defineExpose({
		open,
		close: closePop,
		refresh,
		getMode: getPrintMode,
		getState: printerAdapter.getState,
		isConnected: printerAdapter.isConnected
	})
</script>

<style lang="scss" scoped>
	.printer-mask {
		position: fixed;
		top: 0;
		left: 0;
		z-index: 998;
		width: 100%;
		height: 100vh;
		background-color: rgba(0, 0, 0, 0.2);
	}

	.printer-pop {
		position: fixed;
		left: 0;
		bottom: 0;
		z-index: 999;
		display: flex;
		flex-direction: column;
		box-sizing: border-box;
		width: 100%;
		height: 360px;
		overflow: hidden;
		border-radius: 16px 16px 0 0;
		background-color: #ffffff;
		transform: translateY(360px);
		transition: transform 0.3s;

		&.is-show {
			transform: none;
		}
	}

	.printer-head {
		display: flex;
		flex-shrink: 0;
		align-items: center;
		box-sizing: border-box;
		height: 52px;
		padding: 0 14px;
		background-color: #01aefa;

		.head-btn {
			display: flex;
			align-items: center;
			justify-content: center;
			width: 28px;
			height: 28px;
			border-radius: 14px;

			&.head-btn-hover {
				opacity: 0.6;
			}
		}

		.head-title {
			flex: 1;
			text-align: center;
			font-size: 15px;
			font-weight: 600;
			color: #ffffff;
		}
	}

	.printer-list {
		box-sizing: border-box;
		height: 264px;
		overflow: hidden;
	}

	/* 打印方式快捷切换条: 高度与头部一起从列表高度里扣除, 面板总高仍为 360px */
	.printer-mode {
		display: flex;
		flex-shrink: 0;
		align-items: center;
		box-sizing: border-box;
		height: 44px;
		padding: 0 14px;
		border-bottom: 1px solid #f2f3f5;

		.mode-label {
			font-size: 13px;
			color: #6b7280;
		}

		.mode-switch {
			display: flex;
			margin-left: auto;
			padding: 3px;
			border-radius: 8px;
			background-color: #f2f4f7;
		}

		.mode-item {
			min-width: 74px;
			padding: 5px 0;
			border-radius: 6px;
			text-align: center;
			font-size: 12px;
			color: #6b7280;

			&.is-active {
				font-weight: 600;
				color: #ffffff;
				background-color: #01aefa;
			}

			&.mode-item-hover {
				opacity: 0.7;
			}
		}
	}

	.printer-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		box-sizing: border-box;
		height: 52px;
		margin: 0 14px;
		border-bottom: 1px solid #f2f3f5;

		&.printer-item-hover {
			opacity: 0.6;
		}

		.item-left {
			display: flex;
			flex: 1;
			align-items: center;
			overflow: hidden;
		}

		.item-name {
			margin-left: 10px;
			overflow: hidden;
			white-space: nowrap;
			text-overflow: ellipsis;
			font-size: 14px;
			color: #2b2f33;

			&.is-active {
				color: #24a35a;
			}
		}

		.item-right {
			flex-shrink: 0;
			margin-left: 10px;
		}

		.item-status {
			font-size: 12px;
			color: #9aa1ab;

			&.is-on {
				color: #24a35a;
			}

			&.is-ing {
				color: #01aefa;
			}

			&.is-error {
				color: #ef5350;
			}
		}
	}

	.printer-empty {
		padding: 40px 0;
		text-align: center;
		font-size: 12px;
		color: #9aa1ab;
	}

	/* 纯 CSS 打印机图标, 与采购订单明细页保持一致 */
	.ico-printer {
		position: relative;
		flex-shrink: 0;
		width: 22px;
		height: 22px;

		.paper {
			position: absolute;
			top: 0;
			left: 5px;
			width: 12px;
			height: 7px;
			border-radius: 1px;
			background-color: #01aefa;
		}

		.body {
			position: absolute;
			top: 6px;
			left: 1px;
			width: 20px;
			height: 10px;
			border-radius: 2px;
			background-color: #01aefa;
		}

		.output {
			position: absolute;
			top: 13px;
			left: 4px;
			width: 14px;
			height: 8px;
			border-radius: 1px;
			background-color: #ffffff;
			border-bottom: 3px solid #01aefa;
			box-sizing: border-box;
		}
	}
</style>