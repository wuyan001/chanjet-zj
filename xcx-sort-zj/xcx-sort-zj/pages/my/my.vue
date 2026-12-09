<template>
	<view class="container">

	<!-- 系统设置: 打印方式与纸张尺寸, 与打印机面板共用同一份本地配置 -->
	<uni-section title="系统设置" type="line">
		<view class="setting-item" hover-class="setting-item-hover" @click="gotoSetting">
			<view class="setting-main">
				<text class="setting-name">打印设置</text>
				<text class="setting-desc">打印方式：{{ printModeText }} · 纸张：{{ paperText }}</text>
			</view>
			<uni-icons type="right" size="14" color="#c0c4cc"></uni-icons>
		</view>
	</uni-section>

	<uni-section title="公司简介" type="line">
		<view class="compony">&emsp;&emsp;太原市蓝石数据技术有限公司地处春秋五霸之首的晋国发源地晋源古城的太原市，是一家注重技术研发和技术积累的技术型公司。耐用、好用、实用是我们秉持的产品价值观。我们以锐角的方式专注和聚焦于数字化技术在行业应用价值的研究，以翱翔的姿态修炼包容、沟通和开放的视野。我们用数字化产品和客户一道创造价值，用数字化服务拉近与客户的距离。让我们持续努力，和行业客户并肩前行，做时间的朋友！</view>
			<!-- 	<uni-card title="蓝石数据技术有限公司" extra="额外信息">
					<text class="uni-body">&emsp;&emsp;太原市蓝石数据技术有限公司地处春秋五霸之首的晋国发源地晋源古城的太原市，是一家注重技术研发和技术积累的技术型公司。耐用、好用、实用是我们秉持的产品价值观。我们以锐角的方式专注和聚焦于数字化技术在行业应用价值的研究，以翱翔的姿态修炼包容、沟通和开放的视野。我们用数字化产品和客户一道创造价值，用数字化服务拉近与客户的距离。让我们持续努力，和行业客户并肩前行，做时间的朋友！</text>
				</uni-card> -->
	</uni-section>
	<uni-section title="联系方式" type="line">
				<uni-card >
					<view class="concat_item">
						名&emsp;称:&emsp;太原市蓝石数据技术有限公司
					</view>
					<view class="concat_item">
						地&emsp;址:&emsp;山西省太原市小店区南内环街盛伟大厦六层A座
					</view>
					<view class="concat_item">
						座&emsp;机:&emsp;0351-4063875
					</view>
					<view class="concat_item">
						电&emsp;话:&emsp;13603514186
					</view>
					<view class="concat_item">
						邮&emsp;箱:&emsp;hpg@lansdata.ntesmail.com
					</view>
				</uni-card>
	</uni-section>
<uni-section title="链接" type="line">
	 <view class="lj">
		 <button class="mini-btn" type="primary" size="mini">服务app</button>
	 </view>
	</uni-section>
	</view>
</template>

<script  setup>
	import { ref } from 'vue'
	import { onShow } from '@dcloudio/uni-app'
	import { getPrintMode, getPrintModeText, getPaper, getPaperText } from '@/utils/printSetting.js'

	// 当前设置摘要: 一眼看到现在是标签还是票据, 纸张多大
	const printModeText = ref(getPrintModeText())
	const paperText = ref(getPaperText())

	// 每次回到本页都刷一遍, 保证与设置页/打印机面板里改过的一致
	onShow(() => {
		printModeText.value = getPrintModeText(getPrintMode())
		paperText.value = getPaperText(getPaper())
	})

	const gotoSetting = () => {
		uni.navigateTo({
			url: '/subpkg/setting/setting'
		})
	}
</script>

<style lang="scss">
.container{
	background-color: #fff;

	/* 系统设置条目: 左侧名称+摘要, 右侧箭头 */
	.setting-item{
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin: 0 12px 10px;
		padding: 12px 14px;
		border-radius: 10px;
		background-color: #f8f9fb;

		&.setting-item-hover{
			opacity: 0.7;
		}

		.setting-main{
			display: flex;
			flex-direction: column;
		}

		.setting-name{
			font-size: 14px;
			font-weight: 600;
			color: #1f2328;
		}

		.setting-desc{
			margin-top: 3px;
			font-size: 11px;
			color: #9aa1ab;
		}
	}

	.compony{
		font-size: 14px;
		padding: 0 20px;
		margin-bottom: 30px;
	}
	.concat_item{
		white-space: nowrap;
		user-select: text;
		font-size: 12px;
	}
	/* 顶部多了系统设置区块, 联系方式是第三个 uni-section */
	uni-section:nth-child(3){
		.uni-section-header{
			 padding: 14px 10px 0px;
		}
		
	}
	.lj{
		padding: 4px 20px;
		
	}
	
}
</style>
