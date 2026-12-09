<template>
	<view class="container">
		<!-- 顶部渐变区 -->
		<view class="banner">
			<view class="banner-top">
				<picker class="date-picker" mode="date" :value="currDate" @change="dateChange">
					<view class="date-pill">
						<uni-icons type="calendar" size="14" color="#ffffff"></uni-icons>
						<text class="pill-value">{{ currDate }}</text>
						<view class="pill-caret"></view>
					</view>
				</picker>
				<view class="total-chip">共 {{ statistics.total }} 单</view>
			</view>
		</view>

		<!-- 统计卡片 -->
		<view class="stats-card">
			<view class="stat" v-for="stat in statList" :key="stat.key">
				<text class="stat-num" :class="stat.color">{{ stat.value }}</text>
				<text class="stat-label">{{ stat.label }}</text>
			</view>
		</view>

		<!-- 任务列表 -->
		<view class="section-title">
			<view class="bar"></view>
			<text>任务列表</text>
			<text class="count" v-if="list_data.length">共 {{ list_data.length }} 单</text>
		</view>

		<scroll-view scroll-y="true" class="content">
			<view class="item" v-for="item in list_data" :key="item.id" hover-class="item-hover"
				@click="gotoDetail(item)">
				<view class="item-head">
					<text class="supplier">{{ item.supplierName }}</text>
					<text class="status"
						:class="statusMap[sortState(item)].cls">{{ statusMap[sortState(item)].text }}</text>
				</view>

				<view class="row">
					<text class="label">单据编号</text>
					<text class="value">{{ item.code }}</text>
				</view>
				<view class="row">
					<text class="label">单据日期</text>
					<text class="value">{{ item.bizDate }}</text>
				</view>

				<view class="progress-wrap">
					<view class="progress-head">
						<text class="label">分拣进度</text>
						<text class="progress-count">{{ item.finishCount }}/{{ item.count }}</text>
					</view>
					<progress class="bar" active-color="#f7941e" background-color="#eff1f3" stroke-width="3"
						:percent="item.percent_finish" />
				</view>

				<view class="item-foot">
					<text class="time">{{ item.expectedDeliveryDate }}</text>
					<view class="total">
						<text class="total-label">合计</text>
						<text class="money">¥{{ formatMoney(item.origTotalTaxAmount) }}</text>
					</view>
				</view>
			</view>

			<view class="empty" v-if="!list_data.length">暂无数据</view>
		</scroll-view>
	</view>
</template>

<script setup>
	import { computed, ref } from 'vue'
	import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
	import { timeformate_ymd } from '@/utils/commonutils.js'

	const currDate = ref(timeformate_ymd())
	const list_data = ref([])

	// 日期切换
	const dateChange = (e) => {
		currDate.value = e.detail.value
		requestOrder()
	}

	const requestOrder = async (cb) => {
		try {
			const { data } = await uni.$http.get("xcx/purchase/getOrderByDate", { date: currDate.value })
			list_data.value = (data.data || []).map(item => {
				const count = parseInt(item.count) || 0
				const finishCount = parseInt(item.finishCount) || 0
				item.percent_finish = count > 0 ? (finishCount * 100 / count).toFixed(1) : 0
				return item
			})
		} catch (e) {
			list_data.value = []
		} finally {
			cb && cb()
		}
	}

	// 单据分拣状态:分拣数达到总数视为已分拣,为0视为未分拣,其余为分拣中
	const sortState = (item) => {
		const count = parseInt(item.count) || 0
		const finishCount = parseInt(item.finishCount) || 0
		if (count > 0 && finishCount >= count) return 'done'
		if (finishCount === 0) return 'undo'
		return 'doing'
	}

	const statusMap = {
		done: { text: '已分拣', cls: 'status-done' },
		doing: { text: '分拣中', cls: 'status-doing' },
		undo: { text: '未分拣', cls: 'status-wait' }
	}

	const statistics = computed(() => {
		const stat = { total: list_data.value.length, finished: 0, sorting: 0, unSort: 0 }
		list_data.value.forEach(item => {
			const state = sortState(item)
			if (state === 'done') {
				stat.finished++
			} else if (state === 'doing') {
				stat.sorting++
			} else {
				stat.unSort++
			}
		})
		return stat
	})

	// 统计卡片展示项
	const statList = computed(() => [
		{ key: 'total', label: '单据数量', value: statistics.value.total, color: 'c-total' },
		{ key: 'finished', label: '已分拣单据数', value: statistics.value.finished, color: 'c-done' },
		{ key: 'sorting', label: '分拣中单据数', value: statistics.value.sorting, color: 'c-doing' },
		{ key: 'unSort', label: '未分拣单据数', value: statistics.value.unSort, color: 'c-undo' }
	])

	const formatMoney = (val) => (parseFloat(val) || 0).toFixed(2)

	// 跳转单据明细
	const gotoDetail = (row) => {
		uni.navigateTo({
			url: '/subpkg/purchaseitem/purchaseitem?orderId=' + row.id
		})
	}

	onShow(() => {
		requestOrder()
	})

	onPullDownRefresh(() => {
		requestOrder(() => uni.stopPullDownRefresh())
	})
</script>

<style lang="scss">
	page {
		background-color: #f5f6f8;
	}

	.container {
		display: flex;
		flex-direction: column;
		box-sizing: border-box;
		height: 100vh;
		background-color: #f5f6f8;

		/* 顶部渐变 */
		.banner {
			flex-shrink: 0;
			padding: 12px 16px 52px;
			border-radius: 0 0 18px 18px;
			background: linear-gradient(135deg, #ffc561 0%, #f7941e 100%);

			.banner-top {
				display: flex;
				align-items: center;
				justify-content: space-between;
			}

			.date-pill {
				display: flex;
				align-items: center;
				padding: 5px 10px;
				border-radius: 20px;
				border: 1px solid rgba(255, 255, 255, 0.35);
				background-color: rgba(255, 255, 255, 0.22);

				.pill-value {
					margin-left: 5px;
					font-size: 13px;
					font-weight: 600;
					color: #ffffff;
				}

				.pill-caret {
					width: 0;
					height: 0;
					margin-left: 6px;
					border-left: 4px solid transparent;
					border-right: 4px solid transparent;
					border-top: 5px solid rgba(255, 255, 255, 0.9);
				}
			}

			.total-chip {
				padding: 4px 10px;
				border-radius: 20px;
				border: 1px solid rgba(255, 255, 255, 0.3);
				background-color: rgba(255, 255, 255, 0.22);
				font-size: 12px;
				color: #ffffff;
			}
		}

		/* 统计卡片:上浮压住渐变区 */
		.stats-card {
			display: flex;
			flex-wrap: wrap;
			flex-shrink: 0;
			margin: -40px 12px 0;
			padding: 4px 0;
			border-radius: 12px;
			background-color: #ffffff;
			box-shadow: 0 8px 20px rgba(247, 148, 30, 0.16), 0 2px 6px rgba(17, 24, 39, 0.04);

			.stat {
				display: flex;
				flex-direction: column;
				box-sizing: border-box;
				width: 50%;
				padding: 10px 16px;

				&:nth-child(2n) {
					border-left: 1px solid #f2f3f5;
				}

				&:nth-child(1),
				&:nth-child(2) {
					border-bottom: 1px solid #f2f3f5;
				}

				.stat-num {
					font-size: 20px;
					font-weight: 700;
					line-height: 26px;
				}

				.stat-label {
					margin-top: 2px;
					font-size: 11px;
					color: #9aa1ab;
				}

				.c-total {
					color: #2b2f33;
				}

				.c-done {
					color: #24a35a;
				}

				.c-doing {
					color: #f7941e;
				}

				.c-undo {
					color: #9aa1ab;
				}
			}
		}

		.section-title {
			display: flex;
			align-items: center;
			flex-shrink: 0;
			margin: 14px 12px 8px;
			font-size: 13px;
			font-weight: 600;
			color: #2b2f33;

			.bar {
				width: 3px;
				height: 13px;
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

		.content {
			flex: 1;
			height: 0;
			box-sizing: border-box;
			padding: 0 12px;
			overflow: hidden;

			.item {
				padding: 12px 14px;
				margin-bottom: 10px;
				border-radius: 10px;
				background-color: #ffffff;
				box-shadow: 0 2px 10px rgba(17, 24, 39, 0.05);

				&.item-hover {
					opacity: 0.85;
				}

				.item-head {
					display: flex;
					align-items: center;
					padding-bottom: 8px;
					border-bottom: 1px dashed #eef0f2;

					.supplier {
						flex: 1;
						margin-right: 8px;
						overflow: hidden;
						white-space: nowrap;
						text-overflow: ellipsis;
						font-size: 15px;
						font-weight: 600;
						color: #1f2328;
					}

					.status {
						flex-shrink: 0;
						padding: 2px 8px;
						border-radius: 10px;
						font-size: 11px;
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
					display: flex;
					align-items: center;
					margin-top: 4px;
					line-height: 20px;
				}

				.label {
					font-size: 12px;
					color: #9aa1ab;
				}

				.value {
					margin-left: 8px;
					font-size: 13px;
					color: #2b2f33;
					word-break: break-all;
				}

				.progress-wrap {
					margin-top: 10px;

					.progress-head {
						display: flex;
						align-items: center;
						justify-content: space-between;
						margin-bottom: 4px;
					}

					.progress-count {
						font-size: 12px;
						font-weight: 600;
						color: #f7941e;
					}

					.bar {
						width: 100%;
					}
				}

				.item-foot {
					display: flex;
					align-items: center;
					justify-content: space-between;
					margin-top: 10px;
					padding-top: 8px;
					border-top: 1px dashed #eef0f2;

					.time {
						font-size: 12px;
						color: #9aa1ab;
					}

					.total {
						display: flex;
						align-items: baseline;

						.total-label {
							margin-right: 4px;
							font-size: 11px;
							color: #9aa1ab;
						}

						.money {
							font-size: 15px;
							font-weight: 700;
							color: #f7941e;
						}
					}
				}
			}

			.empty {
				padding: 50px 0;
				text-align: center;
				font-size: 13px;
				color: #9aa1ab;
			}
		}
	}
</style>