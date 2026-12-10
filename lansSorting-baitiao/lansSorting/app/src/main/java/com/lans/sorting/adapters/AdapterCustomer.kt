package com.lans.sorting.adapters

import android.content.Context
import android.graphics.Color
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.chad.library.adapter4.BaseQuickAdapter
import com.chad.library.adapter4.viewholder.DataBindingHolder
import com.lans.sorting.R
import com.lans.sorting.bean.OrderSaleBean
import com.lans.sorting.databinding.ItemCustomerBinding

class AdapterCustomer :BaseQuickAdapter<OrderSaleBean, DataBindingHolder<ItemCustomerBinding>>() {
    override fun onBindViewHolder(
        holder: DataBindingHolder<ItemCustomerBinding>,
        position: Int,
        item: OrderSaleBean?
    ) {
        holder.binding.tvCustname.text = item?.soldToCustName
        holder.binding.tvCustname.isSelected =true
        if (item!!.finishCount > 0){
            if (item.finishCount >= item.count){
                holder.binding.tvSortstate.text = "完成"
                holder.binding.rl.setBackgroundColor(Color.parseColor("#7cca62"))
            }else{
                holder.binding.tvSortstate.text = "进行中"
                holder.binding.rl.setBackgroundColor(Color.parseColor("#ffc000"))
            }
        }else{
            holder.binding.tvSortstate.text = "未分拣"
            holder.binding.rl.setBackgroundColor(Color.parseColor("#c5b955"))
        }
        holder.binding.tvSortprogress.text="${item.finishCount}/${item.count}"
    }

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): DataBindingHolder<ItemCustomerBinding> {
      return  DataBindingHolder(R.layout.item_customer,parent)
    }
}