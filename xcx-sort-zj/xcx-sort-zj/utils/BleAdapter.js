import lansHelpler from "./LansHelper.js"
import feiyaHelper from "./FeiYaHelper.js"

import LansDeviceParameters from "./LansDeviceParameters.js"
import FaYaDeviceParameters from "./FaYaDeviceParameters.js"

export const zero = bleDevice => {
	if (bleDevice.name.toLowerCase().startsWith("faya")) {
		feiyaHelper.zero(bleDevice.deviceId)
	} else {
		lansHelpler.zero(bleDevice.deviceId)
	}
}



export const peel = bleDevice => {
	if (bleDevice.name.toLowerCase().startsWith("faya")) {
		feiyaHelper.peel(bleDevice.deviceId)
	} else {
		lansHelpler.peel(bleDevice.deviceId)
	}
}
//设置电子皮
export const setPeel = (bleDevice, digital) => {
	if (bleDevice.name.toLowerCase().startsWith("faya")) {
		//数值---进行手动扣减
		feiyaHelper.setPeel(bleDevice.deviceId, digital)
	} else {
		lansHelpler.setPeel(bleDevice.deviceId, digital)
	}
}




export const clearPeel = bleDevice => {
	if (bleDevice.name.toLowerCase().startsWith("faya")) {
		feiyaHelper.clearPeel(bleDevice.deviceId)
	} else {
		lansHelpler.clearPeel(bleDevice.deviceId)
	}
}

var uuids = { //默认是蓝石的uuids
	uid_service: '6E400001-B5A3-F393-E0A9-E50E24DCCA9E',
	uid_characteristisc: '6E400003-B5A3-F393-E0A9-E50E24DCCA9E',
	uid_write: '6E400002-B5A3-F393-E0A9-E50E24DCCA9E'
}

export const getUuids = bleDevice => {
	if (!bleDevice) {

	} else if (bleDevice.name.toLowerCase().startsWith("faya")) {
		uuids = FaYaDeviceParameters.uuids
	} else {
		uuids = LansDeviceParameters.uuids
	}
	return uuids
}

//获取已连接设备
export const getConnectdevices = () => {
	return new Promise((resolve) => {
		uni.getConnectedBluetoothDevices({
			services: [uuids.uid_service],
			success(res) {
				resolve(res.devices && res.devices.length > 0 ? res.devices[0] : null)
			},
			fail(res) {
				resolve(null)
			}
		})
	})
}

/**
 * 需要注意:uni.onBLECharacteristicValueChange是累加注册---此方法没有验证---使用前需验证
 */
let listening = false
let weightCallback = null
export const readBleData = (callback) => {
	weightCallback = callback
	if (listening) {
		return
	}
	listening = true
	//下面方法是累加注册---每执行一次就注册一次,所以需要判断
	uni.onBLECharacteristicValueChange(res => {
		if (connect_ble?.name.toLowerCase().includes("faya")) { //飞亚电子秤
			const { weightdata, isStable, isZero, isPeel } = feyahelper.getWeightData(res
				.value)
			weightCallback(weightdata, isStable, isZero, isPeel)
		} else {
			const { weightdata, isStable, isZero, isPeel } = lanshelper.getWeightData(res
				.value)
			weightCallback(weightdata, isStable, isZero, isPeel)
		}

	})
}