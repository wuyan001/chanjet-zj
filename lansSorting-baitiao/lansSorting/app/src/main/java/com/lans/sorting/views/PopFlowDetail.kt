package com.lans.sorting.views

import android.app.Activity
import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupWindow
import com.afollestad.materialdialogs.MaterialDialog
import com.chad.library.adapter4.BaseQuickAdapter
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.lans.sorting.R
import com.lans.sorting.databinding.PopFlowBinding
import com.lans.sorting.utils.DensityUtils
import kotlinx.coroutines.flow.map
import java.math.BigDecimal

class PopFlowDetail(private val ctx: Context, val builer: Builder) : PopupWindow() {
    val binding = PopFlowBinding.inflate(LayoutInflater.from(ctx))
    private val width_screen = DensityUtils.getScreenSize(true)
    private val height_screen = DensityUtils.getScreenSize(false)

    init {
        contentView = binding.root
        isOutsideTouchable = true
        isTouchable = true
        isFocusable = true
        width = (width_screen * 0.4).toInt()
        height = (height_screen * 0.5).toInt()
        initView()
    }

    private fun initView() {
        binding.tvTitle.text = builer.goodsName
        val adapter = MyAdapter()
        binding.rec.adapter = adapter
        adapter.submitList(builer.list)
        val sum = builer.list.fold(BigDecimal.ZERO) { acc, item ->
            acc + BigDecimal(item)
        }
        binding.tvLeiji.text = "累计:${sum}${builer.unit}"

        adapter.addOnItemChildClickListener(R.id.tv_delete) { _, v, position ->
            adapter.removeAt(position)
            adapter.notifyItemRangeChanged(position,adapter.items.size)
            val sum = builer.list.fold(BigDecimal.ZERO) { acc, item ->
                acc + BigDecimal(item)
            }
            binding.tvLeiji.text = "累计:${sum}${builer.unit}"
            //外部回调
//          builer.callback_delete?.invoke(position,adapter.items)



//            MaterialDialog(v.context).show {
//                title(text = "注意")
//                    .message(text = "确定要删除此记录吗-(${adapter.getItem(position)}${builer.unit})?")
//                    .negativeButton(text = "取消")
//                    .positiveButton {
//
//                    }
//
//            }

        }

        binding.btSure.setOnClickListener {
            dismiss()
            builer.callback_delete?.invoke(-1, adapter.items.toMutableList())
//            builer.callback_delete?.invoke(-1, list22)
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
        var callback_delete: ((Int, MutableList<String>) -> Unit)? = null
        var list: List<String> = listOf()
        var goodsName: String = ""
        var unit: String = ""

        fun setDeleteCallback(listenter: (Int, MutableList<String>) -> Unit): Builder {
            this.callback_delete = listenter
            return this
        }

        fun setList(list: List<String>): Builder {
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


        fun build(): PopFlowDetail {
            return PopFlowDetail(context, this)
        }
    }

    inner class MyAdapter : BaseQuickAdapter<String, QuickViewHolder>() {
        override fun onBindViewHolder(
            holder: QuickViewHolder,
            position: Int,
            item: String?
        ) {
            val position = holder.layoutPosition
            holder.setText(R.id.tv_order, "${position+ 1}")
                .setText(R.id.tv_detail, item + "  ${builer.unit}")
        }

        override fun onCreateViewHolder(
            context: Context,
            parent: ViewGroup,
            viewType: Int
        ): QuickViewHolder {
            return QuickViewHolder(R.layout.item_flow_detail, parent)
        }

    }


}