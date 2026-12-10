package com.lans.sorting.utils

import com.lans.sorting.MainApp
import com.lans.sorting.config.filename_backup_txt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileWriter
import java.text.DecimalFormat

object LogsFileUtils {
    /**
     * 协程--使用外部的,可与组件生命周期进行绑定
     */
    @JvmStatic
    suspend fun appenText_io(content: String) {
        withContext(Dispatchers.IO) {
            appenText_ori(content)
        }
    }

    //原始线程
    @JvmStatic
    fun appenText_ori(content: String) {
        val date_hms = DateUtil.getDate_hms3()
        val result = "$date_hms       $content\r\n"
        val file_log = File(MainApp.context.getExternalFilesDir(null), filename_backup_txt)
        if (!file_log.exists()) {
            file_log.createNewFile()
            //不要使用递归,防止陷入死循环
            val result_ = "$date_hms       创建备份文件\r\n"
            file_log.appendText(result_)
        }
        file_log.appendText(result)
//        FileWriter(file_log, true).use {
//            it.append("$date_hms       $content\r\n")
//        }
    }

    fun calCacheSize(): String {
        val file_logs = File(MainApp.context.getExternalFilesDir(null), filename_backup_txt)
        val size = file_logs.length()
        if (size <= 0) return "0 B"

        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(size.toDouble()) / Math.log10(1024.0)).toInt()

        val df = DecimalFormat("#,##0.##")
        return "${df.format(size / Math.pow(1024.0, digitGroups.toDouble()))} ${units[digitGroups]}"
    }

    fun clearLogsFile() {
        try {
            val date_hms = DateUtil.getDate_hms3()
            val result = "$date_hms       日志清理完成\r\n"
            val file_log = File(MainApp.context.getExternalFilesDir(null), filename_backup_txt)
            FileWriter(file_log, false).use { writer ->
                writer.write(result)
            }
        } catch (e: Exception) {
            e.printStackTrace()

        }
    }

}