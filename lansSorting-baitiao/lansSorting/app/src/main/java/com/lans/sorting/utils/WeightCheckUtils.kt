package com.lans.sorting.utils

import android.text.TextUtils
import androidx.core.content.ContextCompat
import com.lans.sorting.MainApp
import com.lans.sorting.R
import com.lans.sorting.bean.ScaleDataBean
import com.lans.sorting.config.settingvalue_open_checkweightoffset
import com.lans.sorting.config.settingvalue_weight_offset
import java.math.BigDecimal
import kotlin.math.abs

object WeightCheckUtils {

    val unit_kg = "kg"
    val unit_jin = "斤"
//    val displayUnit = unit_kg
//    val ratio:Int = 1

    var pair_unit_ratio = Pair(unit_kg, 1)

    //判断是否称重
    fun isWeighUnit(unit: String?): Boolean {
        if (TextUtils.isEmpty(unit)) {
            return false
        }
        val unit2 = unit!!.lowercase()
        //千克,克,  公斤,斤   kg,g
        if (unit2.contains("g") || unit2.contains("斤") || unit2.contains("克")) {
            return true
        }
        return false
    }

    //xml中使用
    fun hasSpec(spec: String?): Boolean {
        return !TextUtils.isEmpty(spec)
    }
    //判断单位是公斤还是斤
    fun checkUnit(unit: String?) {
        if (unit == null) {
            pair_unit_ratio = Pair(unit_kg, 1)
        } else {
            val units = unit.lowercase()
            if (units.contains("k") || units.contains("公") || units.contains("千")) {
                pair_unit_ratio = Pair(unit_kg, 1)
            } else {
                pair_unit_ratio = Pair(unit_jin, 2)

            }
        }

    }


    fun unitClear() {
        pair_unit_ratio = Pair(unit_kg, 1)
    }

    fun getBatterState(volate: Double): String {
        var str = "- - - - - - "
        if (volate == 0.0) {

        } else if (volate < 3.6) {
            str = "欠压"
        } else {
            str = "正常"
        }
        return str
    }

    fun getBatterColor(volate: Double): Int {
        var str = ContextCompat.getColor(MainApp.context, R.color.grey_dark)
        if (volate == 0.0) { //- - - - - -

        } else if (volate < 3.55) {
            str = ContextCompat.getColor(MainApp.context, R.color.red)
        } else if (volate < 4.1) {
            str = ContextCompat.getColor(MainApp.context, R.color.grey_dark)
        } else if (volate < 4.2) {
            str = ContextCompat.getColor(MainApp.context, R.color.green)
        }
        return str

    }

    //是否需要称重呢
    fun checkOffestForColor(isweight: Boolean, scaleData: ScaleDataBean,weightSum:String, orderNum: Double): Int {
        //没有开启,或者不是称重
        if (!settingvalue_open_checkweightoffset || !isweight) {
            return ContextCompat.getColor(MainApp.context, R.color.transparent)
        }
        if (orderNum > 0 && scaleData.isStable) {
            val scaledata_d = (scaleData.scaleData.toDouble()) + weightSum.toDouble()
            val offset_percent_value = orderNum * settingvalue_weight_offset.toDouble() / 100
            val offset_curr = abs(scaledata_d - orderNum)
            if (offset_curr > offset_percent_value) {
                return ContextCompat.getColor(MainApp.context, R.color.red_lighter_gradient3)
            } else {
                return ContextCompat.getColor(MainApp.context, R.color.transparent)
            }
        } else {
            return ContextCompat.getColor(MainApp.context, R.color.transparent)
        }
    }

    //是否需要称重呢
    fun checkOffestForColor(isweight: Boolean, scaleData: ScaleDataBean,weightSum:String, orderNum2: BigDecimal): Int {
      return   checkOffestForColor(isweight,scaleData,weightSum,orderNum2.toDouble())
    }
}
















