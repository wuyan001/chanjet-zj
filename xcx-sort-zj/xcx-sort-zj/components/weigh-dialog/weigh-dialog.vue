<template>
	<uni-popup ref="popup" type="center" :is-mask-click="false">
		<view class="weigh-dialog">
			<view class="weigh-body">
				<view class="weigh-row">
					<text class="weigh-label">商品：</text>
					<text class="weigh-name">{{ productName }}</text>
				</view>
				<view class="weigh-row">
					<text class="weigh-label">重　　量</text>
					<view class="weigh-input">
						<text class="weigh-num">{{ displayWeight }}</text>
					</view>
					<text class="weigh-unit">{{ unit }}</text>
				</view>

				<!-- 双单位货品:追加数量行与单件皮重行,均由用户手动输入 -->
				<view class="weigh-row" v-if="hasDoubleUnit">
					<text class="weigh-label">数　　量</text>
					<view class="weigh-input">
						<input class="weigh-input-el" type="digit" v-model="quantityInput" placeholder="请输入数量"
							placeholder-class="weigh-input-ph" />
					</view>
					<!-- 数量无单位,用空占位撑出与重量行相同的单位栏宽度,保证输入框右边界对齐 -->
					<text class="weigh-unit"></text>
				</view>

				<!-- 单件皮重:仅随确定回传,不参与重量展示与累加 -->
				<view class="weigh-row" v-if="hasDoubleUnit">
					<text class="weigh-label">单件皮重</text>
					<view class="weigh-input">
						<input class="weigh-input-el" type="digit" v-model="tareInput" placeholder="请输入单件皮重"
							placeholder-class="weigh-input-ph" />
					</view>
					<text class="weigh-unit">{{ unit }}</text>
				</view>

				<!-- 仪表操作:置零/去皮/电子皮为设备指令,累加把当前重量记入累计列表 -->
				<view class="weigh-ops">
					<view class="op" hover-class="op-hover" @click="sendCommand('zero')">置零</view>
					<view class="op" hover-class="op-hover" @click="sendCommand('peel')">去皮</view>
					<view class="op" hover-class="op-hover" @click="sendCommand('digitalpeel')">电子皮</view>
					<view class="op" hover-class="op-hover" @click="addRecord">累加</view>
				</view>

				<!-- 累加记录:点击累加后才显示 -->
				<view class="record-box" v-if="records.length">
					<view class="record-head">
						<text class="record-title">累加记录</text>
						<text class="record-count">共 {{ records.length }} 条</text>
						<text class="record-total">总计: {{ totalText }} {{ unit }}</text>
					</view>

					<!-- 一条item的高度是40px;默认直接显示3条---120px -->
					<scroll-view scroll-y="true" class="record-list" :style="{ height: '120px' }">
						<view class="record-item" v-for="(item, index) in records" :key="item.key">
							<text class="record-value"> {{ formatNum(item.value) }} {{ unit }}</text>
							<view class="record-del" hover-class="op-hover" @click="removeRecord(index)">
								<uni-icons type="trash-filled" size="18" color="#ef5350"></uni-icons>
							</view>
						</view>
					</scroll-view>
				</view>
			</view>
			<view class="weigh-footer">
				<view class="btn cancel" hover-class="btn-hover" @click="handleCancel">取消</view>
				<view class="btn confirm" hover-class="btn-hover" @click="handleConfirm">确定</view>
			</view>
		</view>
	</uni-popup>

	<!-- 电子皮输入弹窗:输入皮重后下发 setPeel -->
	<uni-popup ref="peelPopup" type="center" :is-mask-click="false">
		<view class="peel-dialog">
			<view class="peel-title">设置电子皮</view>
			<view class="peel-body">
				<text class="peel-label">皮重</text>
				<view class="peel-input-box">
					<input class="peel-input" type="digit" v-model="peelInput" placeholder="请输入皮重" focus />
					<text class="peel-unit">{{ unit }}</text>
				</view>
			</view>
			<view class="peel-footer">
				<view class="btn cancel" hover-class="btn-hover" @click="closePeel">取消</view>
				<view class="btn confirm" hover-class="btn-hover" @click="confirmPeel">确定</view>
			</view>
		</view>
	</uni-popup>
</template>

<script setup>
	import { computed, ref, watch } from 'vue'
	import * as bleAdapter from '@/utils/BleAdapter.js'

	/*
	 * 称重弹窗
	 * - 外部传入商品信息对象 info(商品名称/称重单位/是否双单位)与电子秤实时重量;
	 * - 电子秤回传重量按 kg 计,unit 为斤时乘 2 换算后展示,累加与回传的也是换算后的值;
	 * - 置零/去皮/电子皮为设备指令,传入 device 时组件直接下发,同时抛出同名事件供外部扩展;
	 * - 累加把当前重量记入下方累计列表,可逐条删除;
	 * - info.hasDoubleUnit 为 true 时(双单位货品)额外提供数量输入行与单件皮重输入行;
	 *   info.quantity / info.tareWeight 有值时作为这两行的默认输入值,未传则留空;
	 * - 点击确定:有累加记录时回传累计总计,否则回传当前重量(Number,两位小数);
	 *   双单位时再回传手动输入的数量(Number,两位小数)与单件皮重(Number,两位小数,不参与重量展示)
	 */
	const props = defineProps({
		modelValue: {
			type: Boolean,
			default: false
		},
		weight: {
			type: [String, Number],
			default: '0.00'
		},
		device: {
			type: Object,
			default: null
		},
		//商品信息对象:由调用方单独构建,包含 productName / unit / hasDoubleUnit
		info: {
			type: Object,
			default: () => ({})
		}
	})
	const emits = defineEmits(['update:modelValue', 'confirm', 'cancel', 'zero', 'peel', 'digitalpeel'])

	//商品信息取值:对 info 各字段做兜底,避免调用方漏传导致展示或换算异常
	const productName = computed(() => (props.info || {}).productName || '')
	const unit = computed(() => (props.info || {}).unit || 'kg')
	const hasDoubleUnit = computed(() => !!(props.info || {}).hasDoubleUnit)

	const popup = ref(null)
	const peelPopup = ref(null)
	const peelInput = ref('')
	// 双单位货品的数量输入值
	const quantityInput = ref('')
	// 双单位货品的单件皮重输入值:仅随确定回传,不参与重量展示与累加
	const tareInput = ref('')

	// 累加记录,元素为 { key, value(Number) }
	const records = ref([])
	let recordKey = 0

	const toNum = (val) => {
		const num = parseFloat(val)
		return isNaN(num) ? 0 : Number(num.toFixed(2))
	}

	const formatNum = (val) => Number(toNum(val)).toFixed(2)

	//电子秤回传重量按 kg 计:称重单位为斤时换算成斤(1kg = 2斤),其余单位原样使用
	const weightRate = computed(() => unit.value === '斤' ? 2 : 1)

	const currentWeight = computed(() => {
		const num = parseFloat(props.weight)
		return isNaN(num) ? 0 : Number((num * weightRate.value).toFixed(2))
	})

	const displayWeight = computed(() => formatNum(currentWeight.value))

	const totalValue = computed(() => Number(records.value.reduce((sum, item) => sum + item.value, 0).toFixed(2)))
	const totalText = computed(() => formatNum(totalValue.value))

	const open = () => {
		popup.value && popup.value.open()
	}

	const close = () => {
		popup.value && popup.value.close()
	}

	//数量/单件皮重回填:外部 info 传入的值大于 0 时作为输入框默认值,未传或为 0 时留空
	const fillInputs = () => {
		if (!hasDoubleUnit.value) {
			return
		}
		const info = props.info || {}
		const qty = parseFloat(info.quantity)
		const tare = parseFloat(info.tareWeight)
		quantityInput.value = isNaN(qty) || qty <= 0 ? '' : String(qty)
		tareInput.value = isNaN(tare) || tare <= 0 ? '' : String(tare)
	}

	watch(() => props.modelValue, (val) => {
		if (val) {
			fillInputs()
			open()
		} else {
			close()
			peelPopup.value && peelPopup.value.close()
			records.value = []
			quantityInput.value = ''
			tareInput.value = ''
		}
	}, {
		immediate: true
	})

	//累加:取电子秤当前重量(已按单位换算)记入列表,最新记录置于最上方
	const addRecord = () => {
		const val = currentWeight.value
		if (val <= 0) {
			return uni.$showMsg('请将货品放置到秤上称重')
		}
		records.value.unshift({ key: ++recordKey, value: val })
	}

	const removeRecord = (index) => {
		records.value.splice(index, 1)
		uni.$showMsg('已删除')
	}

	//仪表指令:有设备对象时直接下发,同时抛出事件
	const sendCommand = (type) => {
		if (type === 'digitalpeel') { //电子皮:先输入皮重再下发
			openPeel()
			return
		}
		if (props.device && props.device.name) {
			if (type === 'zero') {
				bleAdapter.zero(props.device)
			} else if (type === 'peel') {
				bleAdapter.peel(props.device)
			}
		}
		emits(type)
	}

	//电子皮弹窗:输入皮重后调用 setPeel
	const openPeel = () => {
		peelInput.value = ''
		peelPopup.value && peelPopup.value.open()
	}

	const closePeel = () => {
		peelPopup.value && peelPopup.value.close()
	}

	const confirmPeel = () => {
		const val = parseFloat(peelInput.value)
		if (isNaN(val) || val < 0) {
			return uni.$showMsg('请输入正确的皮重')
		}
		if (props.device && props.device.name) {
			bleAdapter.setPeel(props.device, val)
		}
		emits('digitalpeel', val)
		closePeel()
	}

	const handleCancel = () => {
		close()
		emits('update:modelValue', false)
		emits('cancel')
	}

	//有累加记录时返回累计总计,否则返回电子秤当前重量;双单位时再回传数量与单件皮重
	const handleConfirm = () => {
		const val = records.value.length ? totalValue.value : currentWeight.value
		const weight = Number(val.toFixed(2))
		if (!hasDoubleUnit.value) {
			emits('confirm', weight)
			return
		}
		const qty = parseFloat(quantityInput.value)
		if (isNaN(qty) || qty < 0) {
			return uni.$showMsg('请输入数量')
		}
		//单件皮重为选填:未填按 0 回传,填了则校验必须为非负数
		const tareText = String(tareInput.value).trim()
		const tare = tareText === '' ? 0 : parseFloat(tareText)
		if (isNaN(tare) || tare < 0) {
			return uni.$showMsg('请输入正确的单件皮重')
		}
		emits('confirm', weight, Number(qty.toFixed(2)), Number(tare.toFixed(2)))
	}

	defineExpose({
		open,
		close
	})
</script>

<style lang="scss" scoped>
	.weigh-dialog {
		// width: 300px;
		width: 94vw;
		/* 大屏/平板上避免弹窗被拉得过宽 */
		max-width: 520px;
		border-radius: 14px;
		overflow: hidden;
		background-color: #ffffff;

		.weigh-body {
			padding: 18px 16px 16px;
		}

		.weigh-row {
			display: flex;
			align-items: center;

			&:not(:first-child) {
				margin-top: 12px;
			}
		}

		.weigh-label {
			flex-shrink: 0;
			font-size: 15px;
			font-weight: 600;
			color: #1f2328;
		}

		.weigh-name {
			flex: 1;
			overflow: hidden;
			white-space: nowrap;
			text-overflow: ellipsis;
			font-size: 15px;
			font-weight: 600;
			color: #24a35a;
		}

		.weigh-input {
			display: flex;
			align-items: center;
			justify-content: center;
			flex: 1;
			height: 42px;
			margin-left: 8px;
			border-radius: 8px;
			background-color: #f7f8fa;

			.weigh-num {
				font-size: 20px;
				font-weight: 700;
				color: #1f2328;
			}

			/* 数量输入框:与重量展示同高,居中 */
			.weigh-input-el {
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

			.weigh-input-ph {
				font-size: 13px;
				font-weight: 400;
				color: #9aa1ab;
			}
		}

		.weigh-unit {
			flex-shrink: 0;
			/* 单位栏给最小宽度:三行(重量/数量/单件皮重)的单位位宽度一致,输入框右边界才能对齐 */
			min-width: 30px;
			margin-left: 6px;
			font-size: 13px;
			color: #9aa1ab;
		}

		/* 仪表操作按钮行 */
		.weigh-ops {
			display: flex;
			margin-top: 14px;
		}

		.op {
			flex: 1;
			box-sizing: border-box;
			height: 32px;
			line-height: 30px;
			text-align: center;
			font-size: 12px;
			color: #2b2f33;
			border: 1px solid #e5e6eb;
			border-radius: 6px;

			&:not(:first-child) {
				margin-left: 6px;
			}

			&.op-hover {
				opacity: 0.6;
			}
		}

		/* 累加记录 */
		.record-box {
			margin-top: 12px;
			padding: 8px 10px;
			border-radius: 8px;
			background-color: #f7f8fa;
		}

		.record-head {
			display: flex;
			align-items: center;
			padding-bottom: 6px;

			.record-title {
				font-size: 12px;
				font-weight: 600;
				color: #1f2328;
			}

			.record-count {
				margin-left: 6px;
				font-size: 11px;
				color: #8a9099;
			}

			.record-total {
				margin-left: auto;
				font-size: 12px;
				font-weight: 600;
				color: #24a35a;
			}
		}

		.record-list {
			box-sizing: border-box;
		}

		.record-item {
			display: flex;
			align-items: center;
			box-sizing: border-box;
			height: 40px;
			border-top: 1px solid #edeef0;

			.record-value {
				flex: 1;
				font-size: 15px;
				color: #2b2f33;
			}

			.record-del {
				display: flex;
				align-items: center;
				justify-content: center;
				width: 28px;
				height: 100%;
			}
		}

	}

	.peel-dialog {
		width: 260px;
		border-radius: 14px;
		overflow: hidden;
		background-color: #ffffff;

		.peel-title {
			padding: 18px 18px 0;
			text-align: center;
			font-size: 15px;
			font-weight: 600;
			color: #1f2328;
		}

		.peel-body {
			padding: 14px 18px 18px;

			.peel-label {
				display: block;
				font-size: 12px;
				color: #9aa1ab;
			}

			.peel-input-box {
				display: flex;
				align-items: center;
				margin-top: 6px;
				padding: 8px 12px;
				border-radius: 8px;
				background-color: #f7f8fa;

				.peel-input {
					flex: 1;
					font-size: 16px;
					font-weight: 600;
					color: #2b2f33;
				}

				.peel-unit {
					margin-left: 6px;
					font-size: 13px;
					color: #9aa1ab;
				}
			}
		}
	}

	/* 两个弹窗共用的底部按钮 */
	.weigh-footer,
	.peel-footer {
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
</style>