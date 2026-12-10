package com.lans.sorting.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.ViewGroup
import com.chad.library.adapter4.BaseQuickAdapter
import com.chad.library.adapter4.viewholder.DataBindingHolder
import com.lans.sorting.R
import com.lans.sorting.bean.ItemSaleDetail
import com.lans.sorting.bean.StorageBean
import com.lans.sorting.databinding.ItemStorageSelectedBinding

class AdapterStorageSelect :
    BaseQuickAdapter<ItemSaleDetail, DataBindingHolder<ItemStorageSelectedBinding>>() {

    var selectPosition = -1
    private var pre_select = -1

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(
        holder: DataBindingHolder<ItemStorageSelectedBinding>,
        position: Int,
        item: ItemSaleDetail?
    ) {
        holder.binding.tvPici.text = item?.lotNo
        holder.binding.tvMainStorage.text = "主: ${item?.actualWeight}"
        holder.binding.tvSubStorage.text = "辅: ${item?.actualCount}"
        holder.binding.root.isSelected = selectPosition == position
    }

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): DataBindingHolder<ItemStorageSelectedBinding> {
        return DataBindingHolder(R.layout.item_storage_selected, parent)
    }

    fun   hasStorage(bean:StorageBean?):Boolean{
        if (bean == null) return false
       val list =  items.filter { it.lotNo == bean.lotNo }
        return list.isNotEmpty()
    }
}
