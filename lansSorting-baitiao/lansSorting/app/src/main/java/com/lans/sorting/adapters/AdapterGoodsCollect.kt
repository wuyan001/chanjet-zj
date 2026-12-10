package com.lans.sorting.adapters

import android.content.Context
import android.graphics.Color
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.chad.library.adapter4.BaseQuickAdapter
import com.chad.library.adapter4.viewholder.DataBindingHolder
import com.lans.sorting.R
import com.lans.sorting.bean.GoodsSaleCollectBean
import com.lans.sorting.bean.OrderSaleBean
import com.lans.sorting.databinding.ItemCustomerBinding
import com.lans.sorting.databinding.ItemGoodsCollectBinding

class AdapterGoodsCollect :BaseQuickAdapter<GoodsSaleCollectBean, DataBindingHolder<ItemGoodsCollectBinding>>() {
    override fun onBindViewHolder(
        holder: DataBindingHolder<ItemGoodsCollectBinding>,
        position: Int,
        item: GoodsSaleCollectBean?
    ) {
        holder.binding.tvGoodsname.text = item?.productName
        holder.binding.tvGoodsname.isSelected =true
        if (item!!.totalSortCustomer > 0){
            if (item.totalSortCustomer >= item.totalCustomer){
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
//        holder.binding.tvTotalqty.text="任务量:${item.totalTransQty}${item.unit}"
        holder.binding.tvTotalqty.text="任务量:${item.orderCountTitle}"
        holder.binding.tvSortprogress.text="${item.totalSortCustomer}/${item.totalCustomer}"
    }

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): DataBindingHolder<ItemGoodsCollectBinding> {
      return  DataBindingHolder(R.layout.item_goods_collect,parent)
    }
}