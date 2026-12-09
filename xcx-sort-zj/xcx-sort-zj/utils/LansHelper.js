import deviceParameters from './LansDeviceParameters.js'
import {
	getStable,
	getWeight,
	getZeroLight,
	getPeelLight
} from './dataWatchUtils.js'
import * as orders from './device_orders.js'
const regex_dot = /M\dDot/
const getWeightData = (value, isbd) => {
	var originaldata = ab2str(value)

	//toD3M4242B
	if (originaldata.startsWith('V')) { //获取版本号
		deviceParameters.version = originaldata
		const version_s = originaldata.substring(1)
		var version_ = version_s.replace('\.', '')
		deviceParameters.version_int = parseInt(version_)
	}

	if (regex_dot.test(originaldata)) { //获取小数位
		var index = originaldata.lastIndexOf('D')
		var num_s = originaldata.charAt(index - 1)
		deviceParameters.p_dot = parseInt(num_s)
	}
	//开始获取数据
	var originaldata_ = originaldata.split('').reverse().join('')
	//是否稳定
	var isStable = getStable(originaldata_)
	//是否是零点
	var isZero = getZeroLight(originaldata_)
	//是否有去皮值
	var isPeel = getPeelLight(originaldata_)
	var weightdata = ''
	//获取数据
	if (isbd) {
		// console.log('data',originaldata);
		weightdata = originaldata
	} else {
		weightdata = getWeight(originaldata_, deviceParameters.p_dot)
	}


	return {
		weightdata: weightdata,
		isStable: isStable,
		isZero: isZero,
		isPeel: isPeel
	}

}


//6.发送指令
const senddata = (deviceId, order) => {
	// let order = 'BJ02'
	const buffer = new ArrayBuffer(order.length)
	const dataView = new DataView(buffer)
	for (var i = 0; i < order.length; i++) {
		dataView.setUint8(i, order.charAt(i).charCodeAt())
	}
	uni.writeBLECharacteristicValue({
		deviceId: deviceId,
		serviceId: deviceParameters.uuids.uid_service,
		characteristicId: deviceParameters.uuids.uid_write,
		value: buffer,
		success(res) {
			console.log('fasongcg', JSON.stringify(res));
		},
		fail(res) {
			console.log('fasongshibai', JSON.stringify(res));
		}
	})
}

const zero = (deviceId) => {
	if (getIsConnected(deviceId)) {
		senddata(deviceId, orders.order_zero)
	} else {
		uni.showToast({
			title: '请先连接设备',
		})
	}

}

const peel = (deviceId) => {
	if (getIsConnected(deviceId)) {
		senddata(deviceId, orders.order_peel)
	} else {
		uni.showToast({
			title: '请先连接设备',
		})
	}

}
const setPeel = (deviceId, digital) => {
	if (getIsConnected(deviceId)) {
		//1.构建指令

		const valStr = String(digital).trim();
		const index = valStr.indexOf(".")
		if (index !== -1) {
			const num = valStr.length - (index + 1);
			if (num > deviceParameters.p_dot) {
				// 秤是一位小数，但是输入了两位小数
				uni.$showMsg("电子秤为" + deviceParameters.p_dot + "位小数,请输入对应值!")
				return;
			}
		}

		let order = Number(digital).toFixed(deviceParameters.p_dot);
		// 2. 移除小数点
		if (order.includes(".")) {
			order = order.replace(".", "");
		}
		// 3. 前面补 0，直到长度为 5
		const add_0 = 5 - order.length;
		if (add_0 > 0) {
			// JS 中可以用 padStart 一行搞定，比 for 循环更简洁
			order = order.padStart(5, "0");
		}
		console.log("order::" + order);
		// 4. 最终长度校验
		if (order.length > 5) {
			uni.$showMsg("指令转换错误,请重新输入!")
			return;
		}
		//5.拼接指令
		const origin_order = orders.order_s_digital_peel.replace("%s", order)
		senddata(deviceId, origin_order)
		uni.$showMsg("指令发送")

	} else {
		uni.showToast({
			title: '请先连接设备',
		})
	}
}

const clearPeel = (deviceId) => {
	if (getIsConnected(deviceId)) {
		senddata(deviceId, orders.order_clearpeel)
	} else {
		uni.showToast({
			title: '请先连接设备',
		})
	}

}


const getIsConnected = async (deviceId) => {
	await uni.getConnectedBluetoothDevices({
		success(res) {
			if (res.devices.length > 0) {
				const conndevice = res.devices.find(item => item.deviceId === deviceId)
				return conndevice != null
			} else {
				return false
			}
		},
		fail() {
			return false
		}
	})

}



const ab2str = (ab) => {
	return String.fromCharCode.apply(null, new Uint8Array(ab))
}


export default {
	getWeightData,
	senddata,
	zero,
	peel,
	clearPeel,
	setPeel
}