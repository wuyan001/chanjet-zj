package com.lans.sorting.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.ViewGroup
import com.chad.library.adapter4.BaseQuickAdapter
import com.chad.library.adapter4.viewholder.DataBindingHolder
import com.lans.sorting.R
import com.lans.sorting.bean.StorageBean
import com.lans.sorting.databinding.ItemStorageBinding

class AdapterStorage :
    BaseQuickAdapter<StorageBean, DataBindingHolder<ItemStorageBinding>>() {

    var selectPosition = -1
    private var pre_select = -1

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(
        holder: DataBindingHolder<ItemStorageBinding>,
        position: Int,
        item: StorageBean?
    ) {
        holder.binding.tvPici.text = item?.lotNo
        holder.binding.tvProductName.text = item?.productName
//        holder.binding.tvMainStorage.text = "主: ${item?.remainBaseOnHandQty}"
        holder.binding.tvMainStorage.text = "${item?.remainBaseOnHandQty}${item?.baseUomName}"
//        holder.binding.tvSubStorage.text = "辅: ${item?.remainAuxOnHandQty}"


        if (!item?.auxUomName.isNullOrEmpty()){
            holder.binding.tvSubStorage.text = "${item?.remainAuxOnHandQty}${item?.auxUomName?:""}"
        }else{
            holder.binding.tvSubStorage.text =""
        }
        holder.binding.root.isSelected = selectPosition == position
    }

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): DataBindingHolder<ItemStorageBinding> {
        return DataBindingHolder(R.layout.item_storage, parent)
    }

    fun setSelectPositions(position: Int) {
        this.selectPosition = position
        notifyItemChanged(pre_select)
        notifyItemChanged(selectPosition)
        this.pre_select = position
    }

    fun getSelectBean(): StorageBean? {
        return if (selectPosition == -1){
            null;
        }else{
            items[selectPosition]
        }
    }
}
