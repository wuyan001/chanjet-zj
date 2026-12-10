package com.lans.sorting.adapters

import android.content.Context
import android.graphics.Color
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.chad.library.adapter4.BaseQuickAdapter
import com.chad.library.adapter4.viewholder.DataBindingHolder
import com.lans.sorting.R
import com.lans.sorting.bean.ItemBomBean
import com.lans.sorting.bean.OrderSaleBean
import com.lans.sorting.databinding.ItemBomChildBinding
import com.lans.sorting.databinding.ItemCustomerBinding

class AdapterBomItem :BaseQuickAdapter<ItemBomBean, DataBindingHolder<ItemBomChildBinding>>() {
    override fun onBindViewHolder(
        holder: DataBindingHolder<ItemBomChildBinding>,
        position: Int,
        item: ItemBomBean?
    ) {
     holder.binding.item = item
    }

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): DataBindingHolder<ItemBomChildBinding> {
      return  DataBindingHolder(R.layout.item_bom_child,parent)
    }
}