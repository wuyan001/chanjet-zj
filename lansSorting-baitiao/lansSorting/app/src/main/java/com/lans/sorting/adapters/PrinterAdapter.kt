package com.lans.sorting.adapters

import android.content.Context
import android.hardware.usb.UsbDevice
import android.view.ViewGroup
import com.chad.library.adapter4.BaseQuickAdapter
import com.chad.library.adapter4.viewholder.DataBindingHolder
import com.chad.library.adapter4.viewholder.QuickViewHolder
import com.lans.sorting.R
import com.lans.sorting.databinding.ItemPrintBinding

class PrinterAdapter: BaseQuickAdapter<UsbDevice, DataBindingHolder<ItemPrintBinding>>() {


    override fun onBindViewHolder(
        holder: DataBindingHolder<ItemPrintBinding>,
        position: Int,
        item: UsbDevice?
    ) {
      holder.binding.tvName.text = item?.deviceName
         holder.binding.tvProductName.text = item?.productName
          holder.binding.tvPid.text = "pid: ${item?.productId}"
          holder.binding.tvVid.text = "vid: ${item?.vendorId}"
    }

    override fun onCreateViewHolder(
        context: Context,
        parent: ViewGroup,
        viewType: Int
    ): DataBindingHolder<ItemPrintBinding> {
       return  DataBindingHolder(R.layout.item_print,parent)
    }


}