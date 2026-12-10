package com.lans.sorting.bean

import android.os.Parcel
import android.os.Parcelable
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

/**
 * 货品汇总Bean
 */
//@Entity(tableName = "goods_collect")
data class GoodsSaleCollectBean(
//    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var productName: String? = "",//货品名称
    var warehouseName: String? = "",//
    var goodsCategory: String? = "",//
    var productCode: String? = "",//货品编码
    var query_date: String? = "",//查询日期
    var jp: String? = "",//简拼
    var totalCustomer:Int = 0, //总的客户数
    var totalSortCustomer:Int = 0,//已分拣的客户数
//    var totalTransQty:Double = 0.0,//分拣的总数量
//    var totalSortingQty:Double = 0.0,//已分拣的数量
    var bizDate: String? = "",//日期
    var unit: String? = "",//单位
    var orderCountTitle: String? = "",//订货量信息
    var sortCountTitle: String? = "",//分拣量信息
//    var pigFlag:Boolean = false,
    var lotCtrl:Boolean = false,
    var cutProduct:Boolean = false,
    @Ignore
    var list_items: List<OrderItemSaleBean>? = null,
    ):Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readLong(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readInt(),
        parcel.readInt(),
//        parcel.readDouble(),
//        parcel.readDouble(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),

//        parcel.readByte() != 0.toByte(),
        parcel.readByte() != 0.toByte(),
        parcel.readByte() != 0.toByte(),
        parcel.createTypedArrayList(OrderItemSaleBean)
    ) {
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeLong(id)
        parcel.writeString(productName)
        parcel.writeString(warehouseName)
        parcel.writeString(goodsCategory)
        parcel.writeString(productCode)
        parcel.writeString(query_date)
        parcel.writeString(jp)
        parcel.writeInt(totalCustomer)
        parcel.writeInt(totalSortCustomer)
//        parcel.writeDouble(totalTransQty)
//        parcel.writeDouble(totalSortingQty)
        parcel.writeString(bizDate)
        parcel.writeString(unit)
        parcel.writeString(orderCountTitle)
        parcel.writeString(sortCountTitle)
//        parcel.writeByte(if (pigFlag) 1 else 0)
        parcel.writeByte(if (lotCtrl) 1 else 0)
        parcel.writeByte(if (cutProduct) 1 else 0)
        parcel.writeTypedList(list_items)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<GoodsSaleCollectBean> {
        override fun createFromParcel(parcel: Parcel): GoodsSaleCollectBean {
            return GoodsSaleCollectBean(parcel)
        }

        override fun newArray(size: Int): Array<GoodsSaleCollectBean?> {
            return arrayOfNulls(size)
        }
    }
}