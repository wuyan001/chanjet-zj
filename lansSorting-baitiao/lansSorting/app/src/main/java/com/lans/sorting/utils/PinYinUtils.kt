package com.lans.sorting.utils

import net.sourceforge.pinyin4j.PinyinHelper
import java.util.*
object PinYinUtils {
    /**
     * 得到中文首字母（中国 -> ZG）
     * @param str 需要转化的中文字符串
     * @return 大写首字母缩写的字符串
     */
    fun getPinYinHeadChar(str: String): String {
        val convert = StringBuilder()
        for (element in str) {
            val pinyinArray = PinyinHelper.toHanyuPinyinStringArray(element)
            if (pinyinArray != null) {
                convert.append(pinyinArray[0][0])
            } else {
                convert.append(element)
            }
        }
        return convert.toString().lowercase(Locale.getDefault())
    }
}