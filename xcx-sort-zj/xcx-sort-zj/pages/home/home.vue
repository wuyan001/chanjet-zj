<template>
	<view class="container">
		<swiper :autoplay="true" :interval="3000" :duration="1000" circular>
			<swiper-item v-for="item in lbts" :key="item.id">
				<!-- <image class="lbt_item" :src="item.img" mode="aspectFill"></image> -->
				<image class="lbt_item" :src="item" mode="aspectFill"></image>
			</swiper-item>
		</swiper>

		<view class="tabview">
			<button hover-class="is-hover" @click="gotoLogin" type="default" plain="true"
				style="width:60%;height:36px; font-size: 15px;  line-height: 35px;borderColor:transparent;color:#fff;border-radius: 12px; background-color: rgba(48, 68, 73,0.5);">登陆入口</button>
			<!-- <button hover-class="is-hover" @click="gotoLogin" type="default" plain="true"
				style="width:300rpx;height:36px; font-size: 15px; line-height: 35px;borderColor:transparent;color:#fff;background-color: #578f98;">供应方入口</button> -->
		</view>

		<!-- 系统设置: 打印方式与纸张尺寸, 只存本地 -->
		<view class="setting-entry" :style="{ top: (statusBarHeight + 8) + 'px' }" hover-class="setting-hover"
			@click="gotoSetting">
			<uni-icons type="gear" size="20" color="#ffffff"></uni-icons>
		</view>


		<uni-popup ref="popup">
			<view class="logincontainer">
				<view class="title">账号登陆</view>
				<view class="ui-input2">
					<text>账号：</text>
					<uni-easyinput :inputBorder="false" :clearable="false" trim="true" v-model="user.username"
						placeholder="请输入账号" />
				</view>
				<view class="ui-input2">
					<text>密码：</text>
					<uni-easyinput :passwordIcon="false" :clearable="false" :inputBorder="false" trim="true"
						v-model="user.password" placeholder="请输入密码" type="password" />
				</view>
				<!-- 				<view class="zhuyi">
					<label>
						<checkbox  checked="true" style="transform:scale(0.4);color:#ff6600;"/><text class="agree">我已仔细阅读并同意</text>
						<text class="zc">《蓝石数据用户隐私政策》</text>
					</label>
				</view> -->
				<button type="primary"
					style="background-color: #4f6c7a; width: 96%;     border-radius: 15px; height: 30px;font-size: 13px; line-height: 30px;"
					@click="submit">立即登陆</button>
			</view>
		</uni-popup>
	</view>

</template>

<script setup>
	import {
		onBeforeMount,
		onMounted,
		reactive,
		ref
	} from "vue";
	import {
		useUserStore
	} from '@/stores/user'
	import { role_driver } from '@/utils/commonutils';


	import { onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
	const userStore = useUserStore()
	const user = ref({
		username: userStore.userinfo?.username || "",
		password: userStore.userinfo?.password || ""
	})
	const popup = ref(null)

	// 自定义导航栏页面: 设置入口要避开状态栏
	const statusBarHeight = uni.getSystemInfoSync().statusBarHeight || 20

	// 系统设置页: 打印方式 + 纸张尺寸, 只存本地
	const gotoSetting = () => {
		uni.navigateTo({
			url: '/subpkg/setting/setting'
		})
	}

	// 分享给他人
	onShareAppMessage(() => {
		return {
			title: '您的分拣助手！',
			path: '/pages/home/home'
		}
	})
	//分享到朋友圈
	onShareTimeline(() => {
		return {
			title: '蓝石数链',

		}
	})

	onMounted(() => {
		getLbt()
	})

	var lbts = ref([])
	const getLbt = () => {
		// const {data} = await uni.$http.get("xcx/rpc/getHomedata")
		// lbts.value = data.data.list_lbt
		// lbts.value = ['/static/lbt_01.png']
		lbts.value = ['https://www.lansdata.online/static2/lbt_01.png']
	}
	const gotoLogin = () => {
		//呼起底部登陆框
		openpop()
	}
	const openpop = () => {
		popup.value.open('bottom')
	}
	const submit = () => {
		if (!user.value.username || !user.value.password) {
			return uni.$showMsg('账号或密码属于必填项')
		}
		uni.$http.post("login", user.value).then(res => {
			if (res.data.code != 200) {
				uni.showToast({
					title: res.data.msg,
					icon: "error"
				})
			} else {
				popup.value.close()
				const userinfo = res.data.data
				userStore.updateUserInfo(res.data.data)
				uni.navigateTo({
					url: "/subpkg/home/home"
				})
				// const list_roles = userinfo.roles;
				// if (list_roles.includes(role_driver)) { //司机
				// 	uni.navigateTo({
				// 		url: "/subpkg/driverhome/driverhome"
				// 	})
				// } else {
				// 	uni.$showMsg("暂无权限登录")
				// }
				setToken(userinfo.accessToken)
			}



		})
	}
	const setToken = (token) => {
		uni.$http.beforeRequest = (request) => {
			request.header = { "Authorization": token }
		}
	}
</script>

<style lang="scss">
	.container {
		height: 100vh;
		overflow: hidden;
		position: relative;

		swiper {
			height: 100vh;

			swiper-item {
				height: 100%;

				image {
					height: 100%;
					width: 100%;
				}

			}
		}

		.tabview {
			position: absolute;
			width: 100%;
			display: flex;
			justify-content: space-evenly;
			left: 0;
			bottom: 3%;

			.is-hover {

				color: black;
				border-color: black !important;
			}
		}

		/* 右上角系统设置入口: 飘在轮播图上方 */
		.setting-entry {
			position: absolute;
			right: 16px;
			z-index: 10;
			display: flex;
			align-items: center;
			justify-content: center;
			width: 34px;
			height: 34px;
			border-radius: 50%;
			background-color: rgba(48, 68, 73, 0.5);

			&.setting-hover {
				opacity: 0.6;
			}
		}

		.logincontainer {
			padding: 30px;
			margin: 0px auto;
			margin-bottom: 20px;
			width: 62%;
			border-radius: 8px;
			overflow: hidden;
			font-size: 14px;
			color: gray;
			background-color: white;

			.title {
				text-align: center;
				font-size: 16px;
				color: #4f6c7a;
				margin-bottom: 36px;
			}

			.ui-input2 {
				display: flex;
				align-items: center;
				margin-bottom: 20px;
				border: 0.5px darkgray solid;
				padding-left: 4px;
				border-radius: 4px;

				text {
					font-size: 12px;
					color: #4f6c7a;
				}

				&:nth-child(3) {
					margin-bottom: 10px;
				}

			}

			button {
				margin-top: 15px;
			}

			.zhuyi {
				font-size: 8px;

				.agree {}

				.zc {
					color: #ff6600;
					text-decoration: underline;

				}
			}

		}


	}
</style>