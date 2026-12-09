<template>
	<view class="container">
		<!-- 打印方式: 决定发 TSPL 还是 ESC/POS, 只认这里的选择 -->
		<view class="card">
			<view class="card-head">
				<view class="bar"></view>
				<text class="card-title">打印方式</text>
			</view>

			<view class="mode-list">
				<view class="mode-item" v-for="item in modeOptions" :key="item.value"
					:class="{ 'is-active': form.mode === item.value }" hover-class="mode-item-hover"
					@click="selectMode(item.value)">
					<view class="mode-text">
						<text class="mode-name">{{ item.label }}</text>
						<text class="mode-desc">{{ item.desc }}</text>
					</view>
					<view class="mode-check" :class="{ 'is-on': form.mode === item.value }">
						<uni-icons v-if="form.mode === item.value" type="checkmarkempty" size="12"
							color="#ffffff"></uni-icons>
					</view>
				</view>
			</view>

			<view class="tip">标签机选「标签打印」, 小票机选「票据打印」。选错时打印机连接正常但不出纸。</view>
		</view>

		<!-- 纸张尺寸: 决定画布像素, 也决定内容排版范围 -->
		<view class="card">
			<view class="card-head">
				<view class="bar"></view>
				<text class="card-title">纸张尺寸</text>
			</view>

			<view class="form-row">
				<text class="form-label">纸张宽度</text>
				<view class="form-input">
					<input class="input-el" type="digit" v-model="form.widthMm" placeholder="70" />
					<text class="unit">mm</text>
				</view>
			</view>

			<view class="form-row">
				<text class="form-label">纸张高度</text>
				<view class="form-input">
					<input class="input-el" type="digit" v-model="form.heightMm" placeholder="70" />
					<text class="unit">mm</text>
				</view>
			</view>

			<view class="form-row">
				<text class="form-label">打印分辨率</text>
				<view class="dpi-group">
					<view class="dpi-item" v-for="dpi in dpiOptions" :key="dpi.value"
						:class="{ 'is-active': form.dotsPerMm === dpi.value }" hover-class="dpi-item-hover"
						@click="form.dotsPerMm = dpi.value">{{ dpi.label }}</view>
				</view>
			</view>

			<view class="preset">
				<text class="preset-title">常用尺寸</text>
				<view class="preset-list">
					<view class="preset-item" v-for="preset in paperPresets" :key="preset.label"
						hover-class="preset-item-hover" @click="applyPreset(preset)">{{ preset.label }}</view>
				</view>
			</view>

			<view class="tip">画布像素 = 纸张尺寸 × 分辨率。小票机请填有效打印宽度(58mm 机填 48), 否则右侧会被裁掉。</view>
		</view>

		<!-- 底部操作 -->
		<view class="footer">
			<view class="btn ghost" hover-class="btn-hover" @click="testPrint">测试打印</view>
			<view class="btn primary" :class="{ 'is-dirty': dirty }" hover-class="btn-hover" @click="saveAndTip">保存</view>
		</view>

		<!-- 测试打印用离屏画布: 宽高由纸张 mm 换算, 票据打印取整张像素 -->
		<canvas type="2d" id="settingCanvas" class="test-canvas" :style="canvasStyle"></canvas>
	</view>
</template>

<script setup>
	import { computed, reactive, ref } from 'vue'
	import { onLoad } from '@dcloudio/uni-app'
	import * as printerAdapter from '@/utils/PrinterAdapter.js'
	import { printTicket, getTicketPixelSize } from '@/utils/printer/PrinterTicket.js'
	import {
		PRINT_MODE_TICKET,
		PRINT_MODE_OPTIONS,
		PAPER_PRESETS,
		DPI_OPTIONS,
		getPrintMode,
		setPrintMode,
		getPaper,
		setPaper
	} from '@/utils/printSetting.js'

	const modeOptions = PRINT_MODE_OPTIONS
	const paperPresets = PAPER_PRESETS
	const dpiOptions = DPI_OPTIONS

	// 表单只存"正在编辑的值", 保存时才落盘, 退出去不保存就不生效
	const form = reactive({
		mode: getPrintMode(),
		widthMm: '',
		heightMm: '',
		dotsPerMm: 8
	})

	// 已保存的快照: 用来判断是否有未保存改动, 输入框是字符串, 统一按字符串比
	const saved = ref(null)
	const snapshot = () => ({
		mode: form.mode,
		widthMm: String(form.widthMm),
		heightMm: String(form.heightMm),
		dotsPerMm: form.dotsPerMm
	})

	const loadForm = () => {
		const paper = getPaper()
		form.mode = getPrintMode()
		form.widthMm = paper.widthMm
		form.heightMm = paper.heightMm
		form.dotsPerMm = paper.dotsPerMm
		saved.value = snapshot()
	}

	onLoad(() => {
		loadForm()
	})

	// 有未保存改动时保存按钮高亮, 让用户知道"改了还没生效"
	const dirty = computed(() => {
		const before = saved.value
		if (!before) {
			return false
		}
		const now = snapshot()
		return now.mode !== before.mode || now.widthMm !== before.widthMm ||
			now.heightMm !== before.heightMm || now.dotsPerMm !== before.dotsPerMm
	})

	const selectMode = (mode) => {
		if (form.mode === mode) {
			return
		}
		form.mode = mode
	}

	const applyPreset = (preset) => {
		form.widthMm = preset.widthMm
		form.heightMm = preset.heightMm
	}

	// 校验后落盘: 尺寸范围最终由 printSetting 统一收敛, 这里只挡明显填错的空值与 0
	const save = () => {
		const width = parseFloat(form.widthMm)
		const height = parseFloat(form.heightMm)
		if (isNaN(width) || width <= 0) {
			uni.$showMsg('请输入纸张宽度(mm)')
			return false
		}
		if (isNaN(height) || height <= 0) {
			uni.$showMsg('请输入纸张高度(mm)')
			return false
		}
		setPaper({
			widthMm: width,
			heightMm: height,
			dotsPerMm: form.dotsPerMm
		})
		setPrintMode(form.mode)
		// 落盘后重新读一遍: 超范围的值会被收敛, 输入框跟着显示真实生效值
		loadForm()
		return true
	}

	const saveAndTip = () => {
		if (save()) {
			uni.showToast({
				title: '设置已保存',
				icon: 'none'
			})
		}
	}

	// 画布显示尺寸跟纸张换算出来的像素一致, 避免被拉伸
	const canvasStyle = computed(() => {
		const size = getTicketPixelSize({
			widthMm: parseFloat(form.widthMm) || getPaper().widthMm,
			heightMm: parseFloat(form.heightMm) || getPaper().heightMm,
			dotsPerMm: form.dotsPerMm
		})
		return {
			width: size.width + 'px',
			height: size.height + 'px'
		}
	})

	const getCanvas = () => new Promise((resolve, reject) => {
		uni.createSelectorQuery()
			.select('#settingCanvas')
			.fields({
				node: true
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

	// 样张: 把当前设置本身打出来, 出纸即说明方式/尺寸选对了
	const testPayload = () => [{
		label: '打印测试',
		value: form.mode === PRINT_MODE_TICKET ? '票据打印' : '标签打印'
	}, {
		label: '纸张尺寸',
		value: form.widthMm + '×' + form.heightMm + 'mm'
	}, {
		label: '分辨率',
		value: (form.dotsPerMm === 12 ? '300' : '203') + 'dpi'
	}, {
		divider: true
	}, {
		label: '提示',
		value: '出纸即设置正确'
	}]

	// 测试打印: 先保存再打, 保证打出来的就是当前这组设置
	const testPrint = async () => {
		if (!printerAdapter.isConnected()) {
			return uni.$showMsg('请先连接打印机')
		}
		if (!save()) {
			return
		}
		uni.showLoading({
			title: '打印中...',
			mask: true
		})
		let error = null
		try {
			const canvas = await getCanvas()
			await printTicket(canvas, {
				rows: testPayload()
			}, {
				mode: getPrintMode(),
				paper: getPaper()
			})
		} catch (e) {
			error = e
		}
		// 先关 loading 再提示, 否则 hideLoading 会把 toast 一起关掉
		uni.hideLoading()
		uni.$showMsg(error ? (error.message || '打印失败') : '已发送打印')
	}
</script>

<style lang="scss">
	page {
		background-color: #f5f6f8;
	}

	/* 测试打印用的离屏画布: 宽高由纸张 mm 换算后绑定到 style */
	.test-canvas {
		position: fixed;
		left: -9999px;
		top: 0;
		pointer-events: none;
	}

	.container {
		box-sizing: border-box;
		min-height: 100vh;
		padding: 10px 12px 88px;

		.card {
			margin-bottom: 10px;
			padding: 12px;
			border-radius: 12px;
			background-color: #ffffff;
			box-shadow: 0 2px 10px rgba(17, 24, 39, 0.05);
		}

		.card-head {
			display: flex;
			align-items: center;
			margin-bottom: 10px;

			.bar {
				width: 3px;
				height: 13px;
				margin-right: 6px;
				border-radius: 2px;
				background-color: #f08a3c;
			}

			.card-title {
				font-size: 15px;
				font-weight: 600;
				color: #1f2328;
			}
		}

		/* 打印方式: 两张大卡片, 点击即选中 */
		.mode-list {
			.mode-item {
				display: flex;
				align-items: center;
				justify-content: space-between;
				box-sizing: border-box;
				margin-bottom: 8px;
				padding: 10px 12px;
				border: 1px solid #eef0f3;
				border-radius: 10px;
				background-color: #fafbfc;

				&:last-child {
					margin-bottom: 0;
				}

				&.is-active {
					border-color: #2f6bff;
					background-color: #eef2ff;
				}

				&.mode-item-hover {
					opacity: 0.7;
				}

				.mode-text {
					display: flex;
					flex-direction: column;
				}

				.mode-name {
					font-size: 14px;
					font-weight: 600;
					color: #1f2328;
				}

				.mode-desc {
					margin-top: 2px;
					font-size: 11px;
					color: #9aa1ab;
				}

				.mode-check {
					display: flex;
					flex-shrink: 0;
					align-items: center;
					justify-content: center;
					box-sizing: border-box;
					width: 20px;
					height: 20px;
					border: 1px solid #dcdfe6;
					border-radius: 50%;
					background-color: #ffffff;

					&.is-on {
						border-color: #2f6bff;
						background-color: #2f6bff;
					}
				}
			}
		}

		/* 尺寸行: 左标签右输入 */
		.form-row {
			display: flex;
			align-items: center;
			justify-content: space-between;
			padding: 8px 0;
			border-bottom: 1px dashed #f2f3f5;

			.form-label {
				font-size: 13px;
				color: #6b7280;
			}

			.form-input {
				display: flex;
				align-items: center;

				.input-el {
					width: 76px;
					height: 30px;
					padding: 0 8px;
					border: 1px solid #e5e8ec;
					border-radius: 6px;
					font-size: 14px;
					color: #1f2328;
					text-align: right;
					background-color: #fafbfc;
				}

				.unit {
					margin-left: 6px;
					font-size: 12px;
					color: #9aa1ab;
				}
			}
		}

		/* 分辨率: 两段式胶囊 */
		.dpi-group {
			display: flex;
			padding: 3px;
			border-radius: 8px;
			background-color: #f2f4f7;

			.dpi-item {
				min-width: 66px;
				padding: 5px 0;
				border-radius: 6px;
				text-align: center;
				font-size: 12px;
				color: #6b7280;

				&.is-active {
					font-weight: 600;
					color: #ffffff;
					background-color: #2f6bff;
				}

				&.dpi-item-hover {
					opacity: 0.7;
				}
			}
		}

		.preset {
			margin-top: 10px;

			.preset-title {
				font-size: 11px;
				color: #9aa1ab;
			}

			.preset-list {
				display: flex;
				flex-wrap: wrap;
				margin-top: 6px;
			}

			.preset-item {
				margin: 0 6px 6px 0;
				padding: 5px 10px;
				border: 1px solid #e5e8ec;
				border-radius: 14px;
				font-size: 12px;
				color: #4b5563;
				background-color: #ffffff;

				&.preset-item-hover {
					opacity: 0.6;
				}
			}
		}

		.tip {
			margin-top: 8px;
			font-size: 11px;
			line-height: 1.6;
			color: #9aa1ab;
		}

		/* 底部固定操作条 */
		.footer {
			position: fixed;
			left: 0;
			right: 0;
			bottom: 0;
			display: flex;
			align-items: center;
			box-sizing: border-box;
			padding: 10px 12px calc(10px + constant(safe-area-inset-bottom));
			padding-bottom: calc(10px + env(safe-area-inset-bottom));
			border-top: 1px solid #eef0f3;
			background-color: #ffffff;

			.btn {
				display: flex;
				flex: 1;
				align-items: center;
				justify-content: center;
				height: 42px;
				border-radius: 10px;
				font-size: 15px;
				font-weight: 600;

				&.btn-hover {
					opacity: 0.7;
				}

				&.ghost {
					margin-right: 10px;
					border: 1px solid #2f6bff;
					color: #2f6bff;
					background-color: #ffffff;
				}

				&.primary {
					color: #ffffff;
					background-color: #2f6bff;

					/* 有未保存改动时加深并提示, 默认态略淡表示无需保存 */
					&.is-dirty {
						background-color: #1e56e0;
					}
				}
			}
		}
	}
</style>
