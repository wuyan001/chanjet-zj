package com.lans.sorting.bean

import androidx.room.Embedded
import androidx.room.Relation


data class OrderWithItemsBean(
    @Embedded val  order: OrderSaleBean,
    @Relation(parentColumn = "id", entityColumn  = "orderId")
    val items:List<OrderItemSaleBean>
)