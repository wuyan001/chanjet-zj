package com.lans.sorting.bean
import com.lans.sorting.utils.WeightCheckUtils

/**
 * 也可用MutableLiveData,ObservableField
 */
data class ScaleDataBean (
    val scaleData:String = "0.00",
//    val scaleData:String = "101",
    val isStable:Boolean = false,
    val zeroLight:Boolean=false,
    val peelLight:Boolean=false,
//    val peelData:String="0.00",
    val peelData:Float=0.0f,
    val peelType:String="无皮重",
    val displayUnit:String = WeightCheckUtils.unit_kg

    )
