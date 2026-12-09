import deviceParameters from './FaYaDeviceParameters.js'
// import {
// 	getStable,
// 	getWeight,
// 	getZeroLight,
// 	getPeelLight
// } from './dataWatchUtils.js'

var digital = Number(0) //设置的电子皮
const getWeightData = (value) => {
	var originaldata = ab2str(value)


	// console.log("preData::" + originaldata);
	//开始获取数据
	// var originaldata_ = originaldata.split('').reverse().join('')
	//是否稳定
	// var isStable = getStable(originaldata_)
	//是否是零点
	// var isZero = getZeroLight(originaldata_)
	//是否有去皮值
	// var isPeel = getPeelLight(originaldata_)
	//获取数据
	// var weightdata = getWeight(originaldata_)
	var weightdata = getWeight(originaldata)
	return {
		weightdata: weightdata,
		isStable: true,
		isZero: true,
		isPeel: true
	}

}
const rex_weight = /([-+]?\d+(\.\d+)?)\(kg\)/;

function getWeight(data) {
	const m = data.match(rex_weight);
	if (m) {
		const weightStr = m[1];
		if (weightStr == null) {
			return "0.0";
		}
		var weight = parseFloat(weightStr);
		if (digital != 0) {
			weight = Number((weight - digital).toFixed(2));
		}
		return String(weight);
	} else {
		return "0.0";
	}
}
//设置电子皮
function setPeel(deviceId, val) {
	digital = isNaN(val) ? 0 : Number(val.toFixed(2))
}


//6.发送指令
// const senddata = (deviceId, order) => {
// 	// let order = 'BJ02'
// 	const buffer = new ArrayBuffer(order.length)
// 	const dataView = new DataView(buffer)
// 	for (var i = 0; i < order.length; i++) {
// 		dataView.setUint8(i, order.charAt(i).charCodeAt())
// 	}
// 	uni.writeBLECharacteristicValue({
// 		deviceId: deviceId,
// 		serviceId: deviceParameters.uuidsuid_service,
// 		characteristicId: deviceParameters.uuids.uid_write,
// 		value: buffer,
// 		success(res) {
// 			console.log('fasongcg', JSON.stringify(res));
// 		},
// 		fail(res) {
// 			console.log('fasongshibai', JSON.stringify(res));
// 		}
// 	})
// }

const zero = (deviceId) => {
	if (getIsConnected(deviceId)) {
		uni.writeBLECharacteristicValue({
			deviceId,
			serviceId: deviceParameters.uuids.uid_service,
			characteristicId: deviceParameters.uuids.uid_write,
			value: new Uint8Array([0x02, 0x44, 0x03]).buffer,
			success(res) { console.log('zero发送成功', res) },
			fail(res) { console.log('zero发送失败', res) }
		})
	} else {
		uni.showToast({
			title: '请先连接设备',
		})
	}

}

const peel = (deviceId) => {
	if (getIsConnected(deviceId)) {
		uni.writeBLECharacteristicValue({
			deviceId,
			serviceId: deviceParameters.uuids.uid_service,
			characteristicId: deviceParameters.uuids.uid_write,
			value: new Uint8Array([0x02, 0x45, 0x03]).buffer,
			success(res) { console.log('peel发送成功', res) },
			fail(res) { console.log('peel发送失败', res) }
		})
	} else {
		uni.showToast({
			title: '请先连接设备',
		})
	}

}

var timer = null

const startTimer = (deviceId) => {
	if (timer) {
		clearInterval(timer)
		timer = null
	}

	timer = setInterval(() => {
		uni.writeBLECharacteristicValue({
			deviceId,
			serviceId: deviceParameters.uuids.uid_service,
			characteristicId: deviceParameters.uuids.uid_write,
			value: new Uint8Array([0x02, 0x42, 0x03]).buffer,
			success(res) {},
			fail(res) { console.log('读重量发送失败', res) }
		})
	}, 100)
}

const stopTimer = () => {
	if (timer) {
		clearInterval(timer)
		timer = null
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
const clearPeel = (deviceId) => {
	if (getIsConnected(deviceId)) {
		uni.$showMsg("当前电子秤不支持清皮操作")
	} else {
		uni.showToast({
			title: '请先连接设备',
		})
	}

}


const ab2str = (ab) => {
	return String.fromCharCode.apply(null, new Uint8Array(ab))
}

const uuids = () => {
	return {
		uid_service: '0000ffe0-0000-1000-8000-00805f9b34fb',
		uid_characteristisc: '0000ffe1-0000-1000-8000-00805f9b34fb',
		uid_write: '0000ffe2-0000-1000-8000-00805f9b34fb'
	}
}

export default {
	getWeightData,
	// senddata,
	zero,
	peel,
	uuids,
	startTimer,
	stopTimer,
	clearPeel,
	setPeel
}