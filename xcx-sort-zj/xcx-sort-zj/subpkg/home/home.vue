<template>
	<view class="container">
		<!-- 欢迎信息 -->
		<view class="header">
			<view class="header-left">
				<view class="hello">
					<text class="hello-label">欢迎回来：</text>
					<text class="hello-name">{{ userName }}</text>
				</view>
				<view class="meta">
					<uni-icons type="calendar" size="13" color="#9aa1ab"></uni-icons>
					<text class="meta-text">{{ todayText }}</text>
				</view>
			</view>

			<!-- 系统设置: 打印方式与纸张尺寸, 只存本地 -->
			<view class="setting-entry" hover-class="setting-entry-hover" @click="gotoSetting">
				<uni-icons type="gear" size="18" color="#2f6bff"></uni-icons>
			</view>
		</view>

		<!-- 功能入口 -->
		<view class="entries">
			<view class="entry" hover-class="entry-hover" @click="gotoSaleOrder">
				<view class="entry-icon icon-order">
					<view class="ico-doc">
						<view class="doc-line"></view>
						<view class="doc-line short"></view>
						<view class="doc-line"></view>
					</view>
				</view>
				<text class="entry-text">销售订单</text>
			</view>
			<view class="entry" hover-class="entry-hover" @click="gotoPurchase">
				<view class="entry-icon icon-purchase">
					<view class="ico-truck">
						<view class="truck-box"></view>
						<view class="truck-cab"></view>
						<view class="truck-wheel left"></view>
						<view class="truck-wheel right"></view>
					</view>
				</view>
				<text class="entry-text">采购订单</text>
			</view>
		</view>
	</view>
</template>

<script setup>
	import { computed } from 'vue'
	import { useUserStore } from '@/stores/user'

	const userStore = useUserStore()

	// 用户名称
	const userName = computed(() => userStore.userinfo?.nickname || userStore.userinfo?.nickname || 'XXXX')

	// 当前日期(2026年10月29日 星期四)
	const weekMap = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
	const now = new Date()
	const todayText = `${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 ${weekMap[now.getDay()]}`

	// TODO: 销售订单、采购订单页面创建后在 pages.json 中注册即可直接跳转
	const gotoPage = (url) => {
		uni.navigateTo({
			url,
			fail: () => uni.$showMsg('功能开发中')
		})
	}
	const gotoSaleOrder = () => gotoPage('/subpkg/driverhome/driverhome')
	const gotoPurchase = () => gotoPage('/subpkg/purchaseorder/purchaseorder')

	// 系统设置页: 打印方式 + 纸张尺寸, 只存本地
	const gotoSetting = () => gotoPage('/subpkg/setting/setting')
</script>

<style lang="scss">
	page {
		background-color: #ffffff;
	}

	.container {
		min-height: 100vh;
		padding: 24rpx 36rpx 0;
		background-color: #ffffff;

		.header {
			display: flex;
			align-items: flex-start;
			justify-content: space-between;
			padding-bottom: 48rpx;

			.setting-entry {
				display: flex;
				flex-shrink: 0;
				align-items: center;
				justify-content: center;
				width: 64rpx;
				height: 64rpx;
				border-radius: 50%;
				background-color: #eef2ff;

				&.setting-entry-hover {
					opacity: 0.6;
				}
			}

			.hello {
				display: flex;
				align-items: flex-end;
				font-size: 40rpx;
				font-weight: 600;
				line-height: 1.3;

				.hello-label {
					color: #1a1a1a;
				}

				.hello-name {
					color: #2f6bff;
				}
			}

			.meta {
				display: flex;
				align-items: center;
				margin-top: 14rpx;
				font-size: 24rpx;
				color: #9aa1ab;

				.meta-text {
					margin-left: 8rpx;
				}
			}
		}

		.entries {
			display: flex;

			.entry {
				display: flex;
				flex-direction: column;
				align-items: center;
				width: 184rpx;

				&.entry-hover {
					opacity: 0.6;
				}

				.entry-icon {
					display: flex;
					align-items: center;
					justify-content: center;
					width: 80rpx;
					height: 80rpx;
					border-radius: 50%;

					&.icon-order {
						background-color: #e3eafc;
					}

					&.icon-purchase {
						background-color: #fce6d9;
					}
				}

				.entry-text {
					margin-top: 16rpx;
					font-size: 24rpx;
					color: #333333;
				}
			}
		}

		/* 销售订单图标 */
		.ico-doc {
			display: flex;
			flex-direction: column;
			justify-content: center;
			box-sizing: border-box;
			width: 26rpx;
			height: 32rpx;
			padding: 0 5rpx;
			border: 2rpx solid #4c7fe8;
			border-radius: 4rpx;
			background-color: #ffffff;

			.doc-line {
				width: 100%;
				height: 2rpx;
				margin-bottom: 4rpx;
				border-radius: 2rpx;
				background-color: #4c7fe8;

				&.short {
					width: 10rpx;
				}

				&:last-child {
					margin-bottom: 0;
				}
			}
		}

		/* 采购订单图标 */
		.ico-truck {
			position: relative;
			width: 46rpx;
			height: 30rpx;

			.truck-box {
				position: absolute;
				left: 0;
				top: 2rpx;
				box-sizing: border-box;
				width: 26rpx;
				height: 20rpx;
				border: 2rpx solid #f08a3c;
				border-radius: 4rpx;
			}

			.truck-cab {
				position: absolute;
				left: 26rpx;
				top: 10rpx;
				box-sizing: border-box;
				width: 18rpx;
				height: 12rpx;
				border: 2rpx solid #f08a3c;
				border-left: none;
				border-radius: 0 6rpx 4rpx 0;
			}

			.truck-wheel {
				position: absolute;
				bottom: 2rpx;
				box-sizing: border-box;
				width: 10rpx;
				height: 10rpx;
				border: 2rpx solid #f08a3c;
				border-radius: 50%;

				&.left {
					left: 6rpx;
				}

				&.right {
					right: 8rpx;
				}
			}
		}
	}
</style>