package com.lans.sorting.utils

import android.os.Build
import androidx.annotation.RequiresApi
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

/**
 * Created by admin on 2017/8/31.
 */
object DateUtil {
    fun getDate_ymd():String{
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        return format.format(Date())
    }
    fun getDate_ymd2():String{
        val format = SimpleDateFormat("yyyyMMdd", Locale.CHINA)
        return format.format(Date())
    }
    fun getDate_ymd3():String{
        val format = SimpleDateFormat("yyyy年MM月dd日", Locale.CHINA)
        return format.format(Date())
    }
    fun getWeekDay():String{
        val calendar = Calendar.getInstance()
        val week = calendar.get(Calendar.DAY_OF_WEEK) - 1
        return when (week) {
            0 -> "日"
            1 -> "一"
            2 -> "二"
            3 -> "三"
            4 -> "四"
            5 -> "五"
            6 -> "六"
            else -> ""
        }
    }
    @RequiresApi(Build.VERSION_CODES.O)
    fun getDate_ymd_yestody():String{
        DateUtil.getDate_ymd()
        val currentDate = LocalDate.now()
        // 获取昨日日期
        val yesterdayDate = currentDate.minusDays(1)

        // 格式化日期为指定格式：yyyy-MM-dd
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val yestody = yesterdayDate.format(formatter)
        return  yestody
    }
    fun date2String(date: Date?): String {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        return format.format(date)
    }


    fun getDate_hms():String{
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)
        return format.format(Date())
    }
    fun getDate_hms2():String{
        val format = SimpleDateFormat("yyyyMMddHHmmss", Locale.CHINA)
        return format.format(Date())
    }
    fun getDate_hms3():String{
        val format = SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.CHINA)
        return format.format(Date())
    }
    fun long2String(millstime: Long): String {
        val date = Date(millstime)
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA)
        return format.format(date)
    }
}
























