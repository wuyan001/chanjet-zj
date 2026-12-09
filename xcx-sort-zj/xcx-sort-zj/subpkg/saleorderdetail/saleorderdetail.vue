<template>
	<view class="container">
		<tk-view2canvas ref="tkCanvas" :canvas-width="canvasWidth" :canvas-height="canvasHeight">
		</tk-view2canvas>
		<view class="container-fenjian">
			<view class="header">
				<uni-row>
					<uni-col :span="12">
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							data-word="司机:">司机:&ensp;</text>
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							:data-word="order.driverName">{{order.driverName}}</text>
					</uni-col>
					<uni-col :span="12" class="queryInfo">
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							data-word="车辆:">车辆:&ensp;</text>
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							:data-word="order.numberPlate">{{order.numberPlate}}</text>
					</uni-col>
				</uni-row>
				<uni-row>
					<uni-col>
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							data-word="客户:">客户:&ensp;</text>
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							:data-word="order.soldToCustName">{{order.soldToCustName}}</text>
					</uni-col>
				</uni-row>
				<uni-row>
					<uni-col :span="12">
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							data-word="订单日期:">订单日期:&ensp;</text>
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							:data-word="order.bizDate">{{order.bizDate}}</text>
					</uni-col>
					<uni-col :span="12">
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							data-word="路线:">路线:&ensp;</text>
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							:data-word="order.pathName">{{order.pathName}}</text>
					</uni-col>
				</uni-row>
				<uni-row>
					<uni-col :span="12">
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							data-word="合计品种:">合计品种:&ensp;</text>
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							:data-word="order.count">{{order.count}}</text>
					</uni-col>
					<uni-col :span="12">
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							data-word="合计金额:">合计金额:&ensp;</text>
						<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
							:data-word="order.netAmountWithTax">{{order.count}}</text>
					</uni-col>
				</uni-row>
			</view>
			<scroll-view scroll-y="true" class="content">
				<view class="item" v-for="item in list_data" :key="item.id">
					<uni-row>
						<uni-col :span="16">
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								data-word="货品名称:">货品名称:&ensp;</text>
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								:data-word="item.productName">{{item.productName}}
							</text>
						</uni-col>
						<uni-col :span="8">
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								data-word="规格:">规格:&ensp;</text>
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								:data-word="item.productSpecNo">{{item.productSpecNo}}
							</text>
						</uni-col>
					</uni-row>
					<uni-row>
						<uni-col :span="8">
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								data-word="单位:">单位:&ensp;</text>
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								:data-word="item.productBaseUomName">{{item.productBaseUomName}}
							</text>
						</uni-col>
						<uni-col :span="8">
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								data-word="单价:">单价:&ensp;</text>
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								:data-word="item.netPriceWithTax">{{item.netPriceWithTax}}
							</text>
						</uni-col>
						<uni-col :span="8">
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								data-word="金额:">金额:&ensp;</text>
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								:data-word="item.netAmountWithTax">{{item.netAmountWithTax}}
							</text>
						</uni-col>
					</uni-row>
					<uni-row>
						<uni-col :span="8">
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								data-word="订货量:">订货量:&ensp;</text>
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								:data-word="item.transQty">{{item.transQty}}
							</text>
						</uni-col>
						<uni-col :span="8">
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18" data-word="实收数量:"
								@click="openinput(item,0)">实收数量:&ensp;</text>
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								:data-word="item.actualQuantity">{{item.actualQuantity}}
							</text>

						</uni-col>
						<uni-col :span="8">
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18" data-word="实收重量:"
								@click="openinput(item,1)">实收重量:&ensp;</text>
							<text class="queryInfo" data-type="text" data-color="#f00" data-size="18"
								:data-word="item.actualWeight">{{item.actualWeight}}
							</text>

						</uni-col>
					</uni-row>
				</view>
			</scroll-view>
			<!-- 价格输入对话框 -->
			<uni-popup ref="ordercountDialog" type="dialog">
				<uni-popup-dialog mode="input" :title="clickOrderItem?.productName" v-model="dialog_input_value"
					placeholder="请输入" @confirm="countConfirmDialog"></uni-popup-dialog>
			</uni-popup>
			<view class="container-bottom" @click="toCanvas">
				<text>分享</text>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { onLoad, onPullDownRefresh } from "@dcloudio/uni-app"
	import { nextTick, ref } from "vue"
	const orderId = ref(-1)
	const ordercountDialog = ref()
	const tkCanvas = ref()
	const canvasWidth = ref(1200); //就按这个了
	const canvasHeight = ref(2400); //ui更新后,动态修改
	onLoad((options) => {
		orderId.value = options.orderId
		canvasWidth.value = uni.getWindowInfo().windowWidth * 3
		onSearch()
	})
	const list_data = ref([])
	const order = ref({})
	const onSearch = async (cb) => {
		const { data } = await uni.$http.get("xcx/sale/driver/getById?orderId=" + orderId.value)
		order.value = data.data
		list_data.value = data.data.list_items
		list_data.value.forEach(item => {
			if (item.transQty) {
				item.transQty = parseFloat(item.transQty).toFixed(2)
			}
			if (item.netPriceWithTax) {
				item.netPriceWithTax = parseFloat(item.netPriceWithTax).toFixed(2)
			}
		})
		uni.setNavigationBarTitle({
			title: data.data.soldToCustName
		})
		cb && cb()

		nextTick(() => {
			uni.createSelectorQuery().select('.container-fenjian').boundingClientRect(data => {
				canvasHeight.value = data.height * 4
			}).exec()
		})

	}
	const clickOrderItem = ref()
	const dialog_input_value = ref("")
	const openinput = (row, type) => {
		if (order.value.synced) {
			return uni.$showMsg("订单已同步畅捷通产品,禁止修改")
		}
		clickOrderItem.value = row
		clickOrderItem.value.type = type
		if (type == 0) { //计数的
			dialog_input_value.value = clickOrderItem.value.finishTime ? clickOrderItem.value.actualQuantity :
				clickOrderItem.value.transQty
		} else {
			dialog_input_value.value = ""
		}


		if (type == 0 && clickOrderItem.value.isWeigh && !clickOrderItem.value.hasDoubleUnit) {
			return uni.$showMsg("无需输入") //称重的无需输入数量--双单位除外
		} else if (type == 1 && !clickOrderItem.value.isWeigh && !clickOrderItem.value.hasDoubleUnit) {
			return uni.$showMsg("无需输入") //计数的无需输入重量---双单位除外
		}
		ordercountDialog.value.open()
	}
	const countConfirmDialog = async (val) => {
		if (isNaN(parseFloat(val))) {
			uni.$showMsg('请重新输入')
		} else {
			const actualQuantity_pre = clickOrderItem.value.actualQuantity
			const actualWeight_pre = clickOrderItem.value.actualWeight
			if (clickOrderItem.value.type == 0 && !clickOrderItem.value.hasDoubleUnit) { //数量--单纯的数量,双单位中以重量进行计算
				clickOrderItem.value.actualQuantity = parseFloat(val).toFixed(2)
			} else { //重量---双单位
				clickOrderItem.value.actualWeight = parseFloat(val).toFixed(2)
			}
			const { data } = await uni.$http.post('mordersale/customer/saveGoods', clickOrderItem.value)
			if (data.code == 200) {
				uni.$showMsg('已更新')
				ordercountDialog.value.close()
			} else {
				clickOrderItem.value.actualQuantity = actualQuantity_pre
				clickOrderItem.value.actualWeight = actualWeight_pre
				uni.$showMsg(data.msg)
			}
		}
	}
	onPullDownRefresh(() => {
		onSearch(() => uni.stopPullDownRefresh())
	})
	const toCanvas = () => {
		//iOS,画布最大高度是4096
		if (canvasHeight.value >= 4096) {
			//判断是否是iOS
			const systemInfo = uni.getSystemInfoSync()
			if (systemInfo.platform === 'ios') {
				return uni.$showMsg("由于IOS系统4096限制,请先在电脑端或者安卓端导出")
			}
		}

		const arrayInfo = []
		// 1.先查询要绘制的view,image,text相关属性数据
		uni.createSelectorQuery().selectAll('.queryInfo').boundingClientRect().exec((res) => {
			let resArray = res[0]
			for (let i = 0; i < resArray.length; i++) {
				if (resArray[i].dataset.type == 'view') {
					let bgColor = resArray[i].dataset.bgcolor
					let width = resArray[i].width
					let height = resArray[i].height
					let posX = resArray[i].left
					let posY = resArray[i].top
					arrayInfo.push({
						type: 'view',
						width: width,
						height: height,
						bgColor: bgColor,
						posX: posX,
						posY: posY
					})
				} else if (resArray[i].dataset.type == 'image') {
					let type = 'image'
					let src = resArray[i].dataset.src
					let posX = resArray[i].left
					let posY = resArray[i].top
					let width = resArray[i].width
					let height = resArray[i].height
					arrayInfo.push({
						type: 'image',
						src: src,
						width: width,
						height: height,
						posX: posX,
						posY: posY
					})
				} else if (resArray[i].dataset.type == 'text') {
					let type = 'text'
					let color = resArray[i].dataset.color
					let word = resArray[i].dataset.word
					let size = resArray[i].dataset.size
					let posX = resArray[i].left
					let posY = resArray[i].top
					arrayInfo.push({
						type: 'text',
						color: color,
						word: word,
						size: size,
						posX: posX,
						posY: posY
					})
				}
			}
			tkCanvas.value.drawCanvas(arrayInfo)
		})
	}
</script>

<style lang="scss">
	.container {
		background-color: #eff0f1;
		position: relative;
		height: 100vh;
		display: flex;
		flex-direction: column;
		overflow: hidden;

		.container-fenjian {
			display: flex;
			flex-direction: column;
			height: 100vh;
			overflow: hidden;
		}

		.header {
			font-size: 13px;
			color: black;
			padding: 8px;
			background-color: white;
			border-bottom: 1px lightgray solid;
			flex-shrink: 0;
		}

		.content {
			flex: 1;
			height: 0;
			font-size: 13px;
			overflow: hidden;

			.item {
				padding: 4px 8px;
				margin-bottom: 4px;
				background-color: white;
			}
		}

		.container-bottom {
			width: 80%;
			flex-shrink: 0;
			margin: 10px auto;
			display: flex;
			height: 44px;
			overflow: hidden;
			border: 1px white solid;
			align-items: center;
			justify-content: center;
			color: white;
			background-color: #4f6c7a;

			&:active {
				background-color: #fbb957;
			}
		}
	}


	:deep(.uni-row) {
		margin-bottom: 4px;
	}
</style>