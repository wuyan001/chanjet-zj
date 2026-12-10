package com.lans.sorting.dto

import com.lans.sorting.config.default_print_text_size

data class WidgetInfo(
//    val type: String,
    val tag:String,
    val text: String?,
    val textSize: Float= default_print_text_size,
//    val left: Float,
//    val top: Float,
    val leftPercent: Float = 0f,
    val topPercent: Float = 0f,
//    val width: Int,
//    val height: Int

)

data class LayoutInfo(
    var labelWidth: Int,
    var labelHeight: Int,
    var defaultTextSize: Float = default_print_text_size,
//    var btmpWidth: Int,
//    var btmHeight: Int,
    val widgets: List<WidgetInfo>?=null
)