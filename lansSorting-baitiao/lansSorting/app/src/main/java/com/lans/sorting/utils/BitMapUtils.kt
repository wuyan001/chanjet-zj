@file:Suppress("IMPLICIT_CAST_TO_ANY")

package com.lans.sorting.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import com.hztytech.printer.sdk.cloudprintsdk.canvas.QRCodeUtils
import com.lans.sorting.MainApp
import com.lans.sorting.bean.OrderItemSaleBean
import com.lans.sorting.bean.OrderSaleBean
import com.lans.sorting.config.default_print_text_size
import com.lans.sorting.dto.LayoutInfo
import java.util.Locale

object BitMapUtils {

    /**
     * 毫米转换为像素
     */
    fun mm2px(mm: Int, dpi: Int): Int {
        return (mm * dpi / 25.4).toInt()
    }

    fun px2mm(px: Int, dpi: Int): Int {
        return (px * 25.4 / dpi).toInt()
    }


    /**
     * 将LayoutInfo渲染到Bitmap上（使用百分比计算位置）
     * @param layoutInfo 布局信息对象
     * @return 生成的Bitmap对象
     */
    fun renderLayoutToBitmap(
        layoutInfo: LayoutInfo,
        orderSaleBean: OrderSaleBean,
        orderItemSaleBean: OrderItemSaleBean
    ): Bitmap? {
        try {
            val btmWidth = mm2px(layoutInfo.labelWidth, 203)
            val btmHeight = mm2px(layoutInfo.labelHeight, 203)
            val bitmap = Bitmap.createBitmap(
                btmWidth,//使用打印api
                btmHeight,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(bitmap)
            val paint = Paint().apply {
                textSize = 22f
                color = Color.BLACK
                isAntiAlias = true
            }

            // 绘制背景
            canvas.drawColor(Color.WHITE)

            // 绘制所有控件（使用百分比计算位置）
            layoutInfo.widgets?.forEach { widgetInfo ->
                // 根据百分比计算实际位置
                val actualLeft = widgetInfo.leftPercent * btmWidth
                val actualTop = widgetInfo.topPercent * btmHeight
                when (widgetInfo.tag) {
                    "分割线" -> {
                        paint.textSize = default_print_text_size
                        // 绘制分割线
                        val rect = RectF(
                            actualLeft,
                            actualTop,
                            btmWidth.toFloat(),
                            actualTop + 2
                        )
                        canvas.drawRect(rect, paint)
                    }

                    "二维码" -> {
                        paint.textSize = default_print_text_size
                        //1.先生成一个二维码
                        var qrcodeBitmap = QRCodeUtils.getQrcodeBitmap("lans", 80, 80)
                        canvas.drawBitmap(qrcodeBitmap, actualLeft, actualTop, paint)
                    }

                    else -> {
                        // 绘制文本
                        val fontMetrics = paint.fontMetrics  // 获取文字的度量信息
                        val baseline =
                            actualTop - fontMetrics.ascent  // 因为 ascent 是负值，所以 baseline 是正数
                        paint.textSize = widgetInfo.textSize//设置字体大小
                        canvas.drawText(
                            convertText(widgetInfo.tag, orderSaleBean, orderItemSaleBean),//文字获取
                            actualLeft,
                            baseline,
                            paint
                        )
                    }
                }
            }

            return bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }

    }

    fun getBestDpi(): Int {
//        requireContext().resources.displayMetrics.densityDpi   //系统逻辑dpi--不准备
        val metrics = MainApp.context.resources.displayMetrics
        val dpi: Float = metrics.xdpi.takeIf { it > 0 } ?: metrics.ydpi.takeIf { it > 0 }
        ?: metrics.densityDpi.toFloat()
        return dpi.toInt()
    }

    private fun convertText(
        tag: String,
        orderSaleBean: OrderSaleBean,
        orderItemSaleBean: OrderItemSaleBean
    ): String {
        val newText = when (tag) {
            "品名" -> orderItemSaleBean.productName!!
            "规格" -> "$tag:${orderItemSaleBean.productSpecNo}"
//            "单位" -> "$text:${orderItemSaleBean.productSpecNo}"
//            "单价" -> "$text:${orderItemSaleBean.productSpecNo}"
            "订货量" -> "$tag:${orderItemSaleBean.transQty} ${orderItemSaleBean.transUomName}"
            "分拣量" -> {
                var line = ""
                if (orderItemSaleBean.hasDoubleUnit) {
                    val isweightunit = WeightCheckUtils.isWeighUnit(orderItemSaleBean.transUomName)
                    if (isweightunit) {
                        line =
                            "分拣量:${orderItemSaleBean.actualQuantity}${orderItemSaleBean.trans2UomName}/${orderItemSaleBean.actualWeight}${orderItemSaleBean.transUomName}"
                    } else {
                        line =
                            "分拣量:${orderItemSaleBean.actualQuantity}${orderItemSaleBean.transUomName}/${orderItemSaleBean.actualWeight}${orderItemSaleBean.trans2UomName}"
                    }
                } else {
                    var sortCount = "0"
                    var sortUnit = ""
                    if (orderItemSaleBean.isWeigh) {
                        sortCount = orderItemSaleBean.actualWeight.toString()
                        sortUnit = orderItemSaleBean.transUomName!!
                    } else {
                        sortCount = orderItemSaleBean.actualQuantity.toString()
                        sortUnit = orderItemSaleBean.transUomName!!
                    }
                   line = "分拣量:$sortCount$sortUnit"
                }
                if (!orderItemSaleBean.totalActualWeightCount.isNullOrEmpty()){
                    line = line +"/"+orderItemSaleBean.totalActualWeightCount
                }
               return line

            }
//            "金额" -> "$text:${orderItemSaleBean.productSpecNo}"
            "客户" -> "$${orderItemSaleBean.soldToCustName}"
            "分拣员" -> "$tag:${orderItemSaleBean.workerName}"
            "路线" -> "$tag:${orderItemSaleBean.pathName}"
            "司机" -> "$tag:${orderSaleBean.driverName}"
            "车辆" -> "$tag:${orderSaleBean.numberPlate}"
            "筐号" -> {
                //格式化框号
                val index = String.format(Locale.US, "%03d", orderItemSaleBean.index2)
                "$tag:${index}"
            }

//            "分拣日期" -> "$tag:${DateUtil.getDate_hms()}"
            "分拣日期" -> DateUtil.getDate_hms()
            "送货日期" -> "$tag:${orderSaleBean.expectedDeliveryDate}"
            "包裹数" -> "$tag:${orderItemSaleBean.numberOfPackages}"
            else -> tag
        }

        return newText

    }
}
































