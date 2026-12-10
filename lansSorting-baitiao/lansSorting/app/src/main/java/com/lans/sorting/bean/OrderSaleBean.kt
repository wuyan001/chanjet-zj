package com.lans.sorting.bean

import android.os.Parcel
import android.os.Parcelable
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

/**
 * 入库
 */
@Entity(tableName = "order_sale")
data class OrderSaleBean(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0, //订单id
    var code: String? = "",//订单编号
    var soldToCustName: String? = "",//客户名称
    var soldToCustCode:String?="",//客户编码

    var bizDate: String? = "",//单据日期
    var expectedDeliveryDate: String? = "",//预计到货日期---送货日期
    var count: Int = 0,//单据中货品数量
    var finishCount: Int = 0, //已完成数量
    var index2: Long? = null, // 在今天的单据中的排序----依据客户来排序---同一个客户是一个顺序

    var money: String? = "0",//总金额---下发的
    var matCount: String?="", //物资数量
    var comments: String? = "", //备注
    var pathName: String? = "", //路线
    var numberPlate:String?="", //车牌号
    var driverName:String?="", //司机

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
        parcel.readInt(),
        parcel.readInt(),
        parcel.readValue(Long::class.java.classLoader) as? Long,
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.createTypedArrayList(OrderItemSaleBean)
    ) {
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeLong(id)
        parcel.writeString(code)
        parcel.writeString(soldToCustName)
        parcel.writeString(soldToCustCode)
        parcel.writeString(bizDate)
        parcel.writeString(expectedDeliveryDate)
        parcel.writeInt(count)
        parcel.writeInt(finishCount)
        parcel.writeValue(index2)
        parcel.writeString(money)
        parcel.writeString(matCount)
        parcel.writeString(comments)
        parcel.writeString(pathName)
        parcel.writeString(numberPlate)
        parcel.writeString(driverName)
        parcel.writeTypedList(list_items)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<OrderSaleBean> {
        override fun createFromParcel(parcel: Parcel): OrderSaleBean {
            return OrderSaleBean(parcel)
        }

        override fun newArray(size: Int): Array<OrderSaleBean?> {
            return arrayOfNulls(size)
        }
    }
}