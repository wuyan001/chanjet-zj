package com.lans.sorting.views

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import com.lans.sorting.bean.OrderItemSaleBean
import com.lans.sorting.databinding.PopUpdateItemBinding
import com.lans.sorting.utils.DensityUtils
import java.math.BigDecimal

/**
 * 补录信息弹窗---修改订单明细的分拣数量与分拣重量
 */
class PopUpdateItem(private val ctx: Activity, val builder: Builder) : PopupWindow() {
    val binding = PopUpdateItemBinding.inflate(LayoutInflater.from(ctx))
    private val width_screen = DensityUtils.getScreenSize(true)
    private val height_screen = DensityUtils.getScreenSize(false)

    init {
        contentView = binding.root
        isOutsideTouchable = false
        isTouchable = true
        isFocusable = false
        width = (width_screen * 0.5).toInt() //白条信息较多,宽度稍大
        height = (height_screen * 0.4).toInt()
        initView()
    }

    private fun initView() {

        val item = builder.item
        binding.tvTitle.text = item.productName
        if (item.hasDoubleUnit){//双单位--都要显示--不变就可以
            binding.tvActualWeight.text = item.actualWeight?.toString() ?: ""
            binding.tvActualCount.text =  item.actualQuantity?.toString() ?: ""

        }else{
            if (item.isWeigh){
                binding.tvActualWeight.text = item.actualWeight?.toString() ?: ""
                binding.llCount.visibility = View.GONE
            }else{
                binding.tvActualCount.text = item.actualQuantity?.toString() ?: ""
                binding.llWeight.visibility = View.GONE
            }
        }

        binding.tvActualWeight.setOnClickListener {
            val pop = PopNumberKeyboard.Builder(ctx).setArg1(item.productName)
                    .setDecimalMode().setCallEnter { result ->
                        Log.i("xxx","xxx:"+result)
                        item.actualWeight = result
                        binding.tvActualWeight.text = "${result}"
                    }.build()
            pop.showPop()
        }

        binding.tvActualCount.setOnClickListener {
            val pop = PopNumberKeyboard.Builder(ctx).setArg1(item.productName)
                .setDecimalMode().setCallEnter { result ->
                    item.actualQuantity = result
                    binding.tvActualCount.text = "${result}"
                }.build()
            pop.showPop()
        }



        binding.btCancel.setOnClickListener {
            dismiss()
        }




        binding.btSure.setOnClickListener {
            dismiss()
            builder.callback_update?.invoke(item)
        }
    }

    /** 去掉小数末尾多余的0---3.0显示为3 */
//    private fun formatNum(value: Double): String {
//        return BigDecimal(value.toString()).stripTrailingZeros().toPlainString()
//    }

    fun show_center(activity: Activity) {
        if (this.isShowing) {
            dismiss()
        }
        showAtLocation(activity.window.decorView, Gravity.CENTER, 0, 0)
        update()
    }

    class Builder(val context: Activity) {
        var callback_update: ((OrderItemSaleBean) -> Unit)? = null
        var item: OrderItemSaleBean = OrderItemSaleBean()

        fun setItem(item: OrderItemSaleBean): Builder {
            this.item = item
            return this
        }

        fun setUpdateCallback(listener: (OrderItemSaleBean) -> Unit): Builder {
            this.callback_update = listener
            return this
        }

        fun build(): PopUpdateItem {
            return PopUpdateItem(context, this)
        }
    }
}
