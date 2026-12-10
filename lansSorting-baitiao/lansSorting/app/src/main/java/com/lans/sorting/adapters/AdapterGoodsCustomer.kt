package com.lans.sorting.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.alibaba.fastjson.JSON
import com.chad.library.adapter4.BaseQuickAdapter
import com.chad.library.adapter4.viewholder.DataBindingHolder
import com.lans.sorting.R
import com.lans.sorting.bean.OrderItemSaleBean
import com.lans.sorting.bean.OrderSaleBean
import com.lans.sorting.databinding.ItemCustomerBinding
import com.lans.sorting.databinding.ItemCustomerGoodsBinding
import com.lans.sorting.databinding.ItemGoodsCustomer2Binding
import com.lans.sorting.databinding.ItemGoodsCustomerBinding
import com.lans.sorting.utils.WeightCheckUtils
import java.math.BigDecimal

class AdapterGoodsCustomer :
    BaseQuickAdapter<OrderItemSaleBean, DataBindingHolder<ItemGoodsCustomer2Binding>>() {

    var selectPosition = -1
    private var pre_select = -1
   private var multiSelect = false //是否是多选
    val list_multi_items = mutableListOf<OrderItemSaleBean>()

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(
        holder: DataBindingHolder<ItemGoodsCustomer2Binding>,
        position: Int,
        item: OrderItemSaleBean?
    ) {

        holder.binding.tvName.text = item?.soldToCustName
        holder.binding.tvName.isSelected = true
        holder.binding.tvOrdercount.text = "${item?.transQty} ${item?.transUomName}"//只显示订货信息即可--不需要转换



//        if (!item!!.comments.isNullOrEmpty()){
//            holder.binding.tvPs.text="备注:${item.comments}"
//        }else{
//            holder.binding.tvPs.text="备注:无"
//        }

        holder.binding.root.isSelected = selectPosition == position

//        val tv_state = holder.binding.tvState

        if (TextUtils.isEmpty(item!!.finishTime)) { //未分拣
//            holder.binding.tvState.visibility = View.VISIBLE
//            tv_state.text = "未分拣"
//            tv_state.setBackgroundColor(ContextCompat.getColor(context, R.color.yellow3))
            holder.binding.root.setBackgroundResource(R.drawable.selector_goods)
//            holder.binding.tvActual.text = ""
            holder.binding.tvActual.visibility = View.GONE
            holder.binding.llBtns.visibility = View.GONE
        } else {//已分拣
//            tv_state.text = "已分拣"
//            holder.binding.tvState.visibility = View.GONE
//            tv_state.setBackgroundColor(ContextCompat.getColor(context, R.color.grey4))
            holder.binding.root.setBackgroundColor(ContextCompat.getColor(context, R.color.grey4))
            holder.binding.tvActual.visibility = View.VISIBLE
            holder.binding.llBtns.visibility = View.VISIBLE

            if (item.hasDoubleUnit){
                //获取称重单位
                val isweightunit =   WeightCheckUtils.isWeighUnit(item.transUomName)
                if (isweightunit){
                    holder.binding.tvActual.text = "实收: ${item.actualQuantity} ${item.trans2UomName}/${item.actualWeight} ${item.transUomName}"
                }else{
                    holder.binding.tvActual.text = "实收: ${item.actualQuantity} ${item.transUomName}/${item.actualWeight} ${item.trans2UomName}"
                }
            }else{
                if (item.isWeigh){
                    holder.binding.tvActual.text = "实收: ${item.actualWeight} ${item.transUomName}"
                }else{
                    holder.binding.tvActual.text = "实收: ${item.actualQuantity} ${item.transUomName}"
                }
            }
        }

        val cb = holder.binding.cb
        //多选ui
//        if (multiSelect && TextUtils.isEmpty(item.finishTime)) { //是多选并且是没有称重的
        if (multiSelect ) { //都可以多选---针对一键分拣与重置分拣
            cb.visibility = View.VISIBLE
            cb.isChecked = list_multi_items.contains(item) //是否选中
        } else {
            cb.visibility = View.GONE
        }
//        cb.setOnCheckedChangeListener { _, isChecked ->
//            if (isChecked){
//                list_multi_items.add(item)
//            }else{
//                list_multi_items.remove(item)
//            }
//        }

    }

    fun setMultiSelect(multiSelect: Boolean) {
        this.multiSelect = multiSelect
        if (!multiSelect) {
            list_multi_items.clear()
        }
        notifyDataSetChanged()
    }


    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): DataBindingHolder<ItemGoodsCustomer2Binding> {
        return DataBindingHolder(R.layout.item_goods_customer2, parent)
    }

    fun setSelectPositions(position: Int) {
        this.selectPosition = position
        notifyItemChanged(pre_select)
        notifyItemChanged(selectPosition)
        this.pre_select = position

    }
}