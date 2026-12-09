/*
 * GB18030 文本编码
 * 佳博打印机的文字指令需要 GB18030(GBK 超集)字节流, 而不是小程序默认的 UTF-8,
 * 这里按 SDK utils/encoding.js 中 GB18030Encoder 的算法实现编码方向,
 * 索引表见 PrinterGbkTable.js
 */
import gbkIndexes from './PrinterGbkTable.js'

const GB18030 = gbkIndexes['gb18030']
const GB18030_RANGES = gbkIndexes['gb18030-ranges']

// code point -> pointer 的反查表, 首次编码时构建一次
let pointerMap = null

const buildPointerMap = () => {
	const map = {}
	for (let pointer = 0; pointer < GB18030.length; pointer++) {
		const codePoint = GB18030[pointer]
		if (codePoint === null || codePoint === undefined) {
			continue
		}
		if (map[codePoint] === undefined) { // 同一个字可能有多处映射, 取第一个
			map[codePoint] = pointer
		}
	}
	return map
}

// 索引表之外的字符(生僻字)落到 GB18030 四字节区
const rangesPointerFor = codePoint => {
	let offset = 0
	let pointerOffset = 0
	for (let i = 0; i < GB18030_RANGES.length; i++) {
		const entry = GB18030_RANGES[i]
		if (entry[1] <= codePoint) {
			offset = entry[1]
			pointerOffset = entry[0]
		} else {
			break
		}
	}
	return pointerOffset + codePoint - offset
}

/**
 * 把字符串编码成 GB18030 字节数组
 * @param {String|Number} content 待编码内容
 * @return {Array<number>} 字节数组(0-255)
 */
export const encodeGbk = content => {
	const text = (content === null || content === undefined) ? '' : String(content)
	if (!pointerMap) {
		pointerMap = buildPointerMap()
	}

	const bytes = []
	for (const char of text) {
		const codePoint = char.codePointAt(0)

		// 1. ASCII 原样输出
		if (codePoint < 0x80) {
			bytes.push(codePoint)
			continue
		}

		// 2. 落在索引表内的字符: 双字节
		const pointer = pointerMap[codePoint]
		if (pointer !== undefined) {
			const trail = pointer % 190
			const offset = trail < 0x3f ? 0x40 : 0x41
			bytes.push(Math.floor(pointer / 190) + 0x81, trail + offset)
			continue
		}

		// 3. 其余字符走四字节区
		let fourBytePointer = rangesPointerFor(codePoint)
		const byte1 = Math.floor(fourBytePointer / 10 / 126 / 10)
		fourBytePointer -= byte1 * 10 * 126 * 10
		const byte2 = Math.floor(fourBytePointer / 10 / 126)
		fourBytePointer -= byte2 * 10 * 126
		const byte3 = Math.floor(fourBytePointer / 10)
		const byte4 = fourBytePointer - byte3 * 10
		bytes.push(byte1 + 0x81, byte2 + 0x30, byte3 + 0x81, byte4 + 0x30)
	}
	return bytes
}

export default encodeGbk
