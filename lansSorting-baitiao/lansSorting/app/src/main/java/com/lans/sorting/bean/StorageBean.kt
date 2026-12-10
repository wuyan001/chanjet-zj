package com.lans.sorting.bean

import android.os.Parcel
import android.os.Parcelable
import java.math.BigDecimal

data class StorageBean(
    var id:Long = 0,
    var lotNo: String? = "", //批次号
    var baseOnHandQty: BigDecimal = BigDecimal.ZERO,//主存量   100kg
    var auxOnHandQty: BigDecimal = BigDecimal.ZERO,//辅存量   1头
    var remainBaseOnHandQty: BigDecimal = BigDecimal.ZERO,//主存量   100kg
    var remainAuxOnHandQty: BigDecimal = BigDecimal.ZERO,//辅存量   1头
    var productName: String? = "", //货品名称
    var productCode: String? = "", //货品名称
    var baseUomName: String? = "", //主单位
    var auxUomName: String? = "", //辅单位

    var inventoryLotId:Long = 0   //库存批次id
):Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readLong(),
        parcel.readString(),
        BigDecimal(parcel.readString() ?: "0"), // baseOnHandQty
        BigDecimal(parcel.readString() ?: "0"), // auxOnHandQty
        BigDecimal(parcel.readString() ?: "0"), // remainAuxOnHandQty
        BigDecimal(parcel.readString() ?: "0"), // remainAuxOnHandQty
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readLong()
    ) {
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeLong(id)
        parcel.writeString(lotNo)
        parcel.writeString(baseOnHandQty.toString())
        parcel.writeString(auxOnHandQty.toString())
        parcel.writeString(remainBaseOnHandQty.toString())
        parcel.writeString(remainAuxOnHandQty.toString())
        parcel.writeString(productName)
        parcel.writeString(productCode)
        parcel.writeString(baseUomName)
        parcel.writeString(auxUomName)
        parcel.writeLong(inventoryLotId)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<StorageBean> {
        override fun createFromParcel(parcel: Parcel): StorageBean {
            return StorageBean(parcel)
        }

        override fun newArray(size: Int): Array<StorageBean?> {
            return arrayOfNulls(size)
        }
    }
}
