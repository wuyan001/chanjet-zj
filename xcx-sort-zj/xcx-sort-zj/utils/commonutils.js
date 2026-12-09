export const timeformateCode = () => {
	var time = new Date()
	//年月日
	var year = time.getFullYear();
	var month = time.getMonth() + 1;
	month = month < 10 ? '0' + month : month;
	var date = time.getDate();
	date = date < 10 ? '0' + date : date;
	//时分秒
	var h = time.getHours();
	h = h < 10 ? '0' + h : h;
	var m = time.getMinutes();
	m = m < 10 ? '0' + m : m;
	var s = time.getSeconds();
	s = s < 10 ? '0' + s : s;

	return year + "" + month + "" + date + "" + h + m;
}
export const timeformate = () => {
	var time = new Date()
	//年月日
	var year = time.getFullYear();
	var month = time.getMonth() + 1;
	month = month < 10 ? '0' + month : month;
	var date = time.getDate();
	date = date < 10 ? '0' + date : date;
	//时分秒
	var h = time.getHours();
	h = h < 10 ? '0' + h : h;
	var m = time.getMinutes();
	m = m < 10 ? '0' + m : m;
	var s = time.getSeconds();
	s = s < 10 ? '0' + s : s;
	return year + "-" + month + "-" + date + " " + h + ":" + m + ":" + s;
}

export const timeformate_ymd = () => {
	var time = new Date()
	//年月日
	var year = time.getFullYear();
	var month = time.getMonth() + 1;
	month = month < 10 ? '0' + month : month;
	var date = time.getDate();
	date = date < 10 ? '0' + date : date;
	return year + "-" + month + "-" + date;
}
export const timeformate_yestory = () => {
	var today = new Date()

	var time = new Date(today)
	time.setDate(today.getDate() - 1)
	//年月日
	var year = time.getFullYear();
	var month = time.getMonth() + 1;
	month = month < 10 ? '0' + month : month;
	var date = time.getDate();
	date = date < 10 ? '0' + date : date;
	return year + "-" + month + "-" + date;
}
export const timeformate_beforyestory = () => {
	var today = new Date()

	var time = new Date(today)
	time.setDate(today.getDate() - 2)
	//年月日
	var year = time.getFullYear();
	var month = time.getMonth() + 1;
	month = month < 10 ? '0' + month : month;
	var date = time.getDate();
	date = date < 10 ? '0' + date : date;
	return year + "-" + month + "-" + date;
}

export const timeformate_ymd_tomorrow = () => {
	// 获取明天的日期  
	let today = new Date();
	let tomorrow = new Date(today);
	tomorrow.setDate(tomorrow.getDate() + 1);

	// 格式化日期（可选）  
	// 这里我们使用一个简单的格式化方法，只显示年、月、日  
	let formattedTomorrow =
		tomorrow.getFullYear() + '-' +
		('0' + (tomorrow.getMonth() + 1)).slice(-2) + '-' + // 月份是从0开始的，所以需要+1，并且可能需要前导零  
		('0' + tomorrow.getDate()).slice(-2); // 日期可能需要前导零  
	return formattedTomorrow;
}

export const getFirstDayOfMonth = () => {
	// 获取明天的日期  
	let date = new Date();
	date.setDate(1);
	// 格式化日期（可选）  
	// 这里我们使用一个简单的格式化方法，只显示年、月、日  
	let formattedTomorrow =
		date.getFullYear() + '-' +
		('0' + (date.getMonth() + 1)).slice(-2) + '-' + // 月份是从0开始的，所以需要+1，并且可能需要前导零  
		('0' + date.getDate()).slice(-2); // 日期可能需要前导零  
	return formattedTomorrow;
}


export function getStartAndEndOfWeek() {
	const today = new Date();
	const dayOfWeek = today.getDay(); // 获取今天是周几，0 表示周日，1 表示周一，依此类推

	// 计算本周的起始日期（周一）
	let startOfWeek = new Date(today);
	startOfWeek.setDate(today.getDate() - dayOfWeek + (dayOfWeek === 0 ? -6 :
		1)); // 如果今天是周日，需要减去 6 天，否则减去 dayOfWeek - 1 天

	// 计算本周的截止日期（周日）
	let endOfWeek = new Date(startOfWeek);
	endOfWeek.setDate(startOfWeek.getDate() + 6);

	// 格式化日期为字符串（可选）
	const startOfWeekString = startOfWeek.toISOString().split('T')[0];
	const endOfWeekString = endOfWeek.toISOString().split('T')[0];

	return {
		startOfWeek: startOfWeekString,
		endOfWeek: endOfWeekString
	};
}
/**角色*/
export const role_worker = 'worker' //分拣员
export const role_driver = 'driver' //司机


export const isWeigh = unit => {
	if (!unit) {
		return false
	} else {
		if (unit.includes('斤') || unit.includes('g')) {
			return true
		} else {
			return false
		}
	}
}