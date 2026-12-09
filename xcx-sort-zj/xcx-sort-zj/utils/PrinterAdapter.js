/*
 * 蓝牙打印机适配器(佳博打印 SDK)
 *
 * 分层约定与 utils/BleAdapter.js 保持一致:
 * - 连接状态、扫描列表、写特征值等全部放在模块级单例 state 里, 不做组件内局部状态;
 * - uni.onBluetoothAdapterStateChange / onBluetoothDeviceFound /
 *   onBLEConnectionStateChange / onBLECharacteristicValueChange 只在 bindGlobalListeners 里绑定一次;
 * - 组件/页面通过 on(event, handler) 订阅 devices / change / status / progress, 卸载时只 off, 不断开设备;
 *
 * 用法:
 *   import * as printerAdapter from '@/utils/PrinterAdapter.js'
 *   printerAdapter.on('change', device => console.log(device))   // null 表示已断开
 *   await printerAdapter.printEsc(esc => {
 *     esc.init()
 *     esc.setSelectJustification(1)
 *     esc.setCharacterSize(0x11)
 *     esc.setText('分拣单')
 *     esc.setCharacterSize(0)
 *     esc.setText('商品: 苹果 2.5kg\n')
 *     esc.setPrintAndFeedRow(3)
 *   })
 */
import escPrinter from './printer/PrinterEsc.js'
import tscPrinter from './printer/PrinterTsc.js'

// 只保留 GP- 开头的设备(佳博打印机的命名规则), 其它蓝牙设备不进列表
const DEVICE_NAME_PREFIX = 'GP-'
const DEVICE_NAME_PREFIX2 = 'HM-'

const isTargetDevice = name => !!name && (name.toUpperCase().indexOf(DEVICE_NAME_PREFIX) === 0 || name.toUpperCase()
	.indexOf(DEVICE_NAME_PREFIX2) === 0)

// 打印机状态码: 0/4/5/40/41 取自 SDK demo 的返回值约定
const STATUS_TEXT = {
	0: '正常',
	4: '缺纸',
	5: '开盖、缺纸',
	40: '其他错误',
	41: '开盖'
}

const state = {
	adapterReady: false,
	available: false,
	scanning: false,
	devices: [],
	device: null, // { deviceId, name }
	connected: false,
	printing: false,
	serviceId: '',
	characteristicId: '',
	notifyServiceId: '',
	notifyCharacteristicId: '',
	status: null
}

const listeners = {
	devices: [],
	scan: [],
	change: [],
	status: [],
	progress: []
}

const emit = (event, ...args) => {
	(listeners[event] || []).forEach(handler => {
		try {
			handler(...args)
		} catch (e) {
			console.error('printer listener error:', e)
		}
	})
}

export const on = (event, handler) => {
	if (!listeners[event] || typeof handler !== 'function') {
		return
	}
	if (listeners[event].indexOf(handler) === -1) {
		listeners[event].push(handler)
	}
}

export const off = (event, handler) => {
	const list = listeners[event]
	if (!list) {
		return
	}
	const index = list.indexOf(handler)
	if (index > -1) {
		list.splice(index, 1)
	}
}

export const getState = () => ({
	adapterReady: state.adapterReady,
	available: state.available,
	scanning: state.scanning,
	connected: state.connected,
	printing: state.printing,
	device: state.device,
	devices: state.devices,
	status: state.status
})

export const isConnected = () => state.connected

const sleep = ms => new Promise(resolve => setTimeout(resolve, ms))

// 16 位短 uuid 与 128 位全量 uuid 统一后再比较
const normalizeUuid = uuid => {
	const val = String(uuid || '').toUpperCase()
	const short = val.match(/^0000([0-9A-F]{4})-0000-1000-8000-00805F9B34FB$/)
	return short ? short[1] : val
}

const isSameUuid = (a, b) => normalizeUuid(a) === normalizeUuid(b)

const resetConnection = () => {
	state.connected = false
	state.device = null
	state.serviceId = ''
	state.characteristicId = ''
	state.notifyServiceId = ''
	state.notifyCharacteristicId = ''
}

const applyChannels = channels => {
	state.serviceId = channels.serviceId
	state.characteristicId = channels.characteristicId
	state.notifyServiceId = channels.notifyServiceId
	state.notifyCharacteristicId = channels.notifyCharacteristicId
}

const writeValue = packet => new Promise((resolve, reject) => {
	const buffer = new ArrayBuffer(packet.length)
	const view = new DataView(buffer)
	for (let i = 0; i < packet.length; i++) {
		view.setUint8(i, packet[i])
	}
	uni.writeBLECharacteristicValue({
		deviceId: state.device.deviceId,
		serviceId: state.serviceId,
		characteristicId: state.characteristicId,
		value: buffer,
		success: resolve,
		fail: reject
	})
})

const notifyCharacteristic = () => new Promise((resolve, reject) => {
	if (!state.notifyCharacteristicId) {
		return resolve()
	}
	uni.notifyBLECharacteristicValueChange({
		deviceId: state.device.deviceId,
		serviceId: state.notifyServiceId,
		characteristicId: state.notifyCharacteristicId,
		state: true,
		success: resolve,
		fail: reject
	})
})

const getCharacteristics = (deviceId, serviceId) => new Promise(resolve => {
	uni.getBLEDeviceCharacteristics({
		deviceId,
		serviceId,
		success: res => resolve(res.characteristics || []),
		fail: () => resolve([])
	})
})

// 与 SDK demo 的做法一致: 遍历服务与特征值, 找出可写、可读(通知)的特征值
const discoverChannels = async deviceId => {
	const services = await new Promise(resolve => {
		uni.getBLEDeviceServices({
			deviceId,
			success: res => resolve(res.services || []),
			fail: () => resolve([])
		})
	})

	let writeOnly = null
	for (let i = 0; i < services.length; i++) {
		const service = services[i]
		const characteristics = await getCharacteristics(deviceId, service.uuid)
		const writeChar = characteristics.find(item => item.properties &&
			(item.properties.write || item.properties.writeNoResponse))
		if (!writeChar) { // 没有写特征值的服务直接跳过
			continue
		}
		const readChar = characteristics.find(item => item.properties &&
			(item.properties.notify || item.properties.indicate || item.properties.read))
		const channels = {
			serviceId: service.uuid,
			characteristicId: writeChar.uuid,
			notifyServiceId: service.uuid,
			notifyCharacteristicId: (readChar && readChar.uuid) || ''
		}
		if (channels.notifyCharacteristicId) { // 可写可读, 直接采用
			return channels
		}
		if (!writeOnly) {
			writeOnly = channels
		}
	}
	return writeOnly
}

// 打印机状态回包(单字节状态码)
const handleStatusValue = value => {
	const bytes = new Uint8Array(value)
	if (!bytes.length) {
		return
	}
	const code = bytes[0]
	state.status = {
		code,
		text: STATUS_TEXT[code] || '未知状态'
	}
	emit('status', state.status)
}

let listenersBound = false
const bindGlobalListeners = () => {
	if (listenersBound) {
		return
	}
	listenersBound = true

	uni.onBluetoothAdapterStateChange(res => {
		state.available = res.available
		state.scanning = res.discovering
		if (!res.available) {
			state.devices.splice(0, state.devices.length)
			resetConnection()
			emit('devices', state.devices)
			emit('change', null)
		}
	})

	uni.onBluetoothDeviceFound(res => {
		const found = res.devices || []
		found.forEach(device => {
			const name = device.name || device.localName
			if (!isTargetDevice(name)) { // 只收 GP- 开头的打印机
				return
			}
			const index = state.devices.findIndex(item => item.deviceId === device.deviceId)
			if (index === -1) {
				state.devices.push({
					deviceId: device.deviceId,
					name,
					RSSI: device.RSSI
				})
			} else {
				state.devices[index].RSSI = device.RSSI
				state.devices[index].name = name
			}
		})
		if (found.length) {
			emit('devices', state.devices)
		}
	})

	uni.onBLEConnectionStateChange(res => {
		if (state.device && res.deviceId === state.device.deviceId && !res.connected) {
			resetConnection()
			uni.showToast({
				title: '打印机连接断开',
				icon: 'none'
			})
			emit('change', null)
		}
	})

	uni.onBLECharacteristicValueChange(res => {
		// 未连接打印机(或数据来自电子秤等其它设备)时不做状态解析
		if (!state.connected || !state.device || res.deviceId !== state.device.deviceId) {
			return
		}
		if (state.notifyCharacteristicId && !isSameUuid(res.characteristicId, state
				.notifyCharacteristicId)) {
			return
		}
		handleStatusValue(res.value)
	})
}

// 小程序冷启动后蓝牙里可能仍连着打印机, 进入页面时把状态恢复出来
const restoreConnected = () => {
	if (state.connected) {
		return Promise.resolve()
	}
	return new Promise(resolve => {
		uni.getConnectedBluetoothDevices({
			success: async res => {
				// 系统里可能还连着电子秤等设备, 这里同样只认 GP- 开头的打印机
				const list = (res.devices || []).filter(device => {
					const cached = state.devices.find(item => item.deviceId === device
						.deviceId)
					return isTargetDevice((cached && cached.name) || device.name)
				})
				if (!list.length) {
					return resolve()
				}
				const connected = list[0]
				const cached = state.devices.find(item => item.deviceId === connected.deviceId)
				const channels = await discoverChannels(connected.deviceId)
				if (channels) {
					state.device = {
						deviceId: connected.deviceId,
						name: (cached && cached.name) || connected.name || ''
					}
					applyChannels(channels)
					state.connected = true
					await notifyCharacteristic().catch(() => {})
					emit('change', state.device)
				}
				resolve()
			},
			fail: () => resolve()
		})
	})
}

// 初始化蓝牙适配器(可重复调用)
export const initAdapter = () => new Promise((resolve, reject) => {
	bindGlobalListeners()
	if (state.adapterReady) {
		restoreConnected().then(() => resolve(getState()))
		return
	}
	uni.openBluetoothAdapter({
		success: async () => {
			state.adapterReady = true
			state.available = true
			await restoreConnected()
			resolve(getState())
		},
		fail: err => {
			state.adapterReady = false
			if (err && err.errCode === 10001) {
				uni.showToast({
					title: '请打开手机蓝牙',
					icon: 'none'
				})
			} else {
				uni.showToast({
					title: '蓝牙不可用',
					icon: 'none'
				})
			}
			reject(err)
		}
	})
})

let discoveryTimer = null
const clearDiscoveryTimer = () => {
	if (discoveryTimer) {
		clearTimeout(discoveryTimer)
		discoveryTimer = null
	}
}

/**
 * 开始搜索打印机
 * @param {Object} options { duration: 搜索时长(ms), 默认 10000 }
 */
export const startDiscovery = (options = {}) => {
	const duration = options.duration || 10000
	return initAdapter().then(() => new Promise((resolve, reject) => {
		clearDiscoveryTimer()
		state.devices.splice(0, state.devices.length)
		emit('devices', state.devices)
		uni.startBluetoothDevicesDiscovery({
			allowDuplicatesKey: true,
			success: () => {
				state.scanning = true
				emit('scan', true)
				discoveryTimer = setTimeout(() => stopDiscovery(), duration)
				resolve(state.devices)
			},
			fail: err => {
				state.scanning = false
				emit('scan', false)
				uni.showToast({
					title: '搜索失败,请检查蓝牙',
					icon: 'none'
				})
				reject(err)
			}
		})
	}))
}

export const stopDiscovery = () => {
	clearDiscoveryTimer()
	if (!state.scanning) {
		return
	}
	state.scanning = false
	emit('scan', false)
	uni.stopBluetoothDevicesDiscovery({
		complete: () => {}
	})
}

/**
 * 连接打印机
 * @param {Object} device 扫描列表中的设备 { deviceId, name }
 * @return {Promise<Object>} 已连接的设备
 */
export const connect = device => {
	if (!device || !device.deviceId) {
		return Promise.reject(new Error('缺少设备信息'))
	}
	if (state.connected && state.device && state.device.deviceId === device.deviceId) {
		return Promise.resolve(state.device)
	}

	stopDiscovery()

	return initAdapter()
		.then(() => (state.device ? disconnect() : null))
		.then(() => new Promise((resolve, reject) => {
			uni.createBLEConnection({
				deviceId: device.deviceId,
				timeout: 10000,
				success: resolve,
				fail: reject
			})
		}))
		.then(() => discoverChannels(device.deviceId))
		.then(async channels => {
			if (!channels) {
				throw new Error('未找到可写入的特征值')
			}
			state.device = {
				deviceId: device.deviceId,
				name: device.name || ''
			}
			applyChannels(channels)
			state.connected = true
			await notifyCharacteristic().catch(() => {})
			emit('change', state.device)
			return state.device
		})
		.catch(err => {
			const failedDeviceId = device.deviceId
			resetConnection()
			uni.closeBLEConnection({
				deviceId: failedDeviceId,
				complete: () => {}
			})
			uni.showToast({
				title: err && err.message ? err.message : '连接失败',
				icon: 'none'
			})
			return Promise.reject(err)
		})
}

// 断开连接
export const disconnect = () => new Promise(resolve => {
	const device = state.device
	resetConnection()
	emit('change', null)
	if (!device || !device.deviceId) {
		return resolve()
	}
	uni.closeBLEConnection({
		deviceId: device.deviceId,
		complete: () => resolve()
	})
})

const toByteArray = data => {
	if (!data) {
		return []
	}
	if (data instanceof ArrayBuffer) {
		return Array.from(new Uint8Array(data))
	}
	if (ArrayBuffer.isView(data)) {
		return Array.from(new Uint8Array(data.buffer, data.byteOffset, data.byteLength))
	}
	if (Array.isArray(data)) {
		return data.map(item => Number(item) & 0xff)
	}
	return []
}

/**
 * 分包发送打印数据
 * @param {Array|Uint8Array|ArrayBuffer} data 指令字节
 * @param {Object} options { packetSize: 单包字节数(默认 20), interval: 包间隔(ms, 默认 20), copies: 份数(默认 1) }
 */
export const print = async (data, options = {}) => {
	const bytes = toByteArray(data)
	if (!bytes.length) {
		throw new Error('没有可打印的数据')
	}
	if (!state.connected || !state.device) {
		throw new Error('请先连接蓝牙打印机')
	}
	if (state.printing) {
		throw new Error('正在打印,请稍候')
	}

	const packetSize = options.packetSize || 20
	const interval = options.interval === undefined ? 20 : options.interval
	const copies = options.copies && options.copies > 0 ? options.copies : 1 //打印几份
	const total = bytes.length * copies
	let sent = 0

	state.printing = true
	try {
		console.log("start1", Date.now());
		for (let copy = 0; copy < copies; copy++) {
			for (let offset = 0; offset < bytes.length; offset += packetSize) {
				const packet = bytes.slice(offset, offset + packetSize)
				await writeValue(packet)
				sent += packet.length
				emit('progress', {
					sent,
					total
				})
				if (interval > 0) {
					await sleep(interval)
				}
			}
		}
	} finally {
		state.printing = false
		console.log("start2", Date.now());
	}
	return {
		sent,
		total
	}
}

/**
 * ESC/POS 小票打印: 传入指令构造回调
 * @param {Function} builder 形如 esc => { esc.init(); esc.setText('...') }
 */
export const printEsc = (builder, options) => {
	const esc = escPrinter.createNew()
	if (typeof builder === 'function') {
		builder(esc)
	}
	return print(esc.getData(), options)
}

/**
 * TSC 标签打印: 传入指令构造回调
 * @param {Function} builder 形如 tsc => { tsc.setSize(58, 30); tsc.setPagePrint() }
 */
export const printTsc = (builder, options) => {
	const tsc = tscPrinter.createNew()
	if (typeof builder === 'function') {
		builder(tsc)
	}
	return print(tsc.getData(), options)
}

// 查询打印机实时状态(DLE EOT 1), 结果通过 status 事件与 Promise 返回
export const queryStatus = () => {
	if (!state.connected) {
		return Promise.reject(new Error('请先连接蓝牙打印机'))
	}
	return print([0x10, 0x04, 0x01], {
		interval: 0
	}).then(() => state.status)
}