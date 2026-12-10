package com.lans.sorting.views

import android.app.Activity
import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupWindow
import com.chad.library.adapter4.BaseQuickAdapter
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.lans.sorting.R
import com.lans.sorting.bean.ItemSaleDetail
import com.lans.sorting.databinding.PopFlowBinding
import com.lans.sorting.utils.DensityUtils
import java.math.BigDecimal

class PopFlowDetailPig(private val ctx: Context, val builder: Builder) : PopupWindow() {
    val binding = PopFlowBinding.inflate(LayoutInflater.from(ctx))
    private val width_screen = DensityUtils.getScreenSize(true)
    private val height_screen = DensityUtils.getScreenSize(false)

    init {
        contentView = binding.root
        isOutsideTouchable = true
        isTouchable = true
        isFocusable = true
        width = (width_screen * 0.6).toInt() //白条信息较多,宽度稍大
        height = (height_screen * 0.5).toInt()
        initView()
    }

    private fun initView() {
        binding.tvTitle.text = builder.goodsName
        val adapter = MyAdapter()
        binding.rec.adapter = adapter
        adapter.submitList(builder.list)
        val sum = builder.list.fold(BigDecimal.ZERO) { acc, item ->
            acc + item.actualWeight
        }
        binding.tvLeiji.text = "累计:${sum}${builder.unit}"

        adapter.addOnItemChildClickListener(R.id.tv_delete) { _, _, position ->
            adapter.removeAt(position)
            adapter.notifyItemRangeChanged(position, adapter.items.size)
            val sum = adapter.items.fold(BigDecimal.ZERO) { acc, item ->
                acc + item.actualWeight
            }
            binding.tvLeiji.text = "累计:${sum}${builder.unit}"
        }

        binding.btSure.setOnClickListener {
            dismiss()
            builder.callback_delete?.invoke(-1, adapter.items.toMutableList())
        }
    }

    fun show_center(activity: Activity) {
        if (this.isShowing) {
            dismiss()
        }
        showAtLocation(activity.window.decorView, Gravity.CENTER, 0, 0)
        update()
    }

    class Builder(val context: Context) {
        var callback_delete: ((Int, MutableList<ItemSaleDetail>) -> Unit)? = null
        var list: List<ItemSaleDetail> = listOf()
        var goodsName: String = ""
        var unit: String = ""

        fun setDeleteCallback(listener: (Int, MutableList<ItemSaleDetail>) -> Unit): Builder {
            this.callback_delete = listener
            return this
        }

        fun setList(list: List<ItemSaleDetail>): Builder {
            this.list = list
            return this
        }

        fun setGoodsName(title: String): Builder {
            this.goodsName = title
            return this
        }

        fun setUnit(title: String): Builder {
            this.unit = title
            return this
        }

        fun build(): PopFlowDetailPig {
            return PopFlowDetailPig(context, this)
        }
    }

    inner class MyAdapter : BaseQuickAdapter<ItemSaleDetail, QuickViewHolder>() {
        override fun onBindViewHolder(
            holder: QuickViewHolder,
            position: Int,
            item: ItemSaleDetail?
        ) {
            val position = holder.layoutPosition
            holder.setText(R.id.tv_order, "${position + 1}")
                .setText(R.id.tv_lot_no, "批次:${item?.lotNo}")
//                .setText(R.id.tv_base_qty, "主:${item?.baseOnHandQty}")
//                .setText(R.id.tv_aux_qty, "辅:${item?.auxOnHandQty}")
//                .setText(R.id.tv_weight, "重量:${item?.actualWeight}")

                .setText(R.id.tv_base_qty, "主:${item?.actualWeight}")
                .setText(R.id.tv_aux_qty, "辅:${item?.actualCount}")
        }

        override fun onCreateViewHolder(
            context: Context,
            parent: ViewGroup,
            viewType: Int
        ): QuickViewHolder {
            return QuickViewHolder(R.layout.item_flow_detail_pig, parent)
        }
    }
}
