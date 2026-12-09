<template>
	<view class="container">
		<view class="header">
			<view class="date">
				<picker style="width: 100%;" mode="date" :value="currDate" @change="dateChange">
					<text style="color:black;">日期:&emsp;&emsp;</text>
					<text style="color:#fbb957;font-weight: 700;">{{currDate}}</text>
				</picker>
			</view>
			<view class="header-content">
				<uni-row>
					<uni-col :span="16">配送线路:&ensp;&ensp;{{todayInfo.pathName}}</uni-col>
					<uni-col :span="8">客户数量:&ensp;&ensp;{{todayInfo.customerCount}}</uni-col>

				</uni-row>
				<uni-row>
					<view style="margin-top: 6px;">
						<uni-col :span="16">承运车辆:&ensp;&ensp;{{todayInfo.numberPlate}}</uni-col>
						<uni-col :span="8">货品种类:&ensp;&ensp;{{todayInfo.goodsCount}}</uni-col>
					</view>
				</uni-row>
			</view>

		</view>
		<view style="font-size: 13px; margin-left: 7%;color: darkgray;margin-bottom: 8px;">任务列表</view>
		<scroll-view scroll-y="true" class="content">
			<view class="item" @click="gotoDetail(item)" v-for="(item,i) in list_data " :key="i">
				<view class="title1">
					<text>客户名称:&nbsp;&nbsp;{{item.soldToCustName}}</text>
				</view>
				<view class="title2">
					<text>单据编号:&nbsp;&nbsp;{{item.code}}</text>
				</view>
				<view class="title1">
					<text>单据日期:&nbsp;&nbsp;{{item.bizDate}}</text>
				</view>

				<view class="title3">
					<text>验收进度:&nbsp;&nbsp;</text>
					<progress active-color="#fbb957" font-size="13" stroke-width="3" :percent="item.percent_finish" />
					<text>{{item.finishCount}}/{{item.count}}</text>
				</view>
				<view class="title2">
					<!-- 预计到货日期 -->
					<text>{{item.expectedDeliveryDate}}</text>
					<view class="titlesub2">
						<text>合计&nbsp;</text>
						<text class="money">¥{{item.netAmountWithTax}}</text>
					</view>
				</view>
			</view>
		</scroll-view>

	</view>
</template>

<script setup>
	import { onMounted, ref } from 'vue';
	import { timeformate_yestory } from "@/utils/commonutils.js"
	import { onPullDownRefresh, onShow } from "@dcloudio/uni-app"
	const currDate = ref(timeformate_yestory())
	const todayInfo = ref({})

	onShow(() => {
		onSearch()
	})
	const list_data = ref([])
	const onSearch = async (cb) => {
		todayInfo.value = {}
		const { data } = await uni.$http.get("xcx/sale/driver/getOrderByDate", { date: currDate.value })
		cb && cb()
		data.data?.forEach(order => {
			let count = parseInt(order.count)
			if (count != 0) {
				let percent_finish = (order.finishCount * 100 / count).toFixed(1)
				order.percent_finish = percent_finish
			}

		})
		list_data.value = data.data || []
		syncTodayInfo()
	}
	const syncTodayInfo = () => {
		if (list_data.value.length > 0) {
			//1.配送线路
			let firstOrder = list_data.value.at(0)
			todayInfo.value.pathName = firstOrder.pathName
			todayInfo.value.numberPlate = firstOrder.numberPlate
			//客户数量
			let list_soldCustCodes = list_data.value.map(item => item.soldToCustCode)
			let set_soldCustCodes = new Set(list_soldCustCodes)
			todayInfo.value.customerCount = set_soldCustCodes.size
			//货品种类
			let totalCount = list_data.value.reduce((sum, item) => sum + item.count, 0)
			todayInfo.value.goodsCount = totalCount
		}
	}
	const dateChange = (e) => {
		currDate.value = e.detail.value
		onSearch()



	}
	onPullDownRefresh(() => {
		onSearch(() => uni.stopPullDownRefresh())
	})
	const gotoDetail = (row) => {
		uni.navigateTo({
			url: "/subpkg/saleorderdetail/saleorderdetail?orderId=" + row.id
		})
	}
</script>

<style lang="scss">
	.container {
		display: flex;
		padding: 8px 10px;
		height: 100vh;
		background-color: #eff0f1;
		box-sizing: border-box;
		flex-direction: column;
		position: relative;

		.header {
			font-size: 13px;

			background-color: white;
			padding: 4px 8px;
			border: 1px solid darkgrey;
			width: 86%;
			margin: 0px auto;
			margin-bottom: 8px;

			.date {
				padding-left: 12px;
				background-color: white;
				line-height: 40px;
				border-bottom: darkgray 1px solid;
			}

			.header-content {
				padding: 4px 8px;
			}

			// :deep(.uni-row) {
			// 	margin-bottom: 2px;
			// }

		}

		.content {
			flex: 1;
			overflow-y: auto;
			padding-bottom: 50px;
			margin-top: 4px;
			width: 86%;
			margin: 0px auto;

			.item {

				color: black;
				font-size: 12px;
				height: 120px;
				margin: 0px auto;
				border-radius: 6px;
				display: flex;
				flex-direction: column;
				justify-content: space-between;
				padding: 8px;
				margin-bottom: 12px;
				background-color: white;

				&:active {
					background-color: lightgray;
				}

				.title1 {
					color: #fbb957;
				}

				.title2 {

					display: flex;
					justify-content: space-between;

					.titlesub2 {


						.money {
							font-weight: 700;
						}
					}
				}

				.title3 {
					display: flex;
					align-items: center;

					progress {
						flex: 1;
						display: inline-block;
						margin-right: 4px;
					}
				}



			}
		}
	}
</style>