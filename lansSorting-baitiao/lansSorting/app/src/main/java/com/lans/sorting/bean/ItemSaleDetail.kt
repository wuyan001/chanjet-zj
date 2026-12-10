package com.lans.sorting.bean

import android.os.Parcel
import android.os.Parcelable
import com.lans.sorting.utils.DateUtil
import java.math.BigDecimal

data class ItemSaleDetail (
    var lotNo: String? = "", //批次号
//    var baseOnHandQty: BigDecimal = BigDecimal.ZERO,//主存量   100kg--原始的
//    var auxOnHandQty: BigDecimal = BigDecimal.ZERO,//辅存量   1头-----原始的
    var productName: String? = "", //货品名称
    var productCode: String? = "", //货品名称
    var originalProductCode: String? = "", //销售单上的名称
    var bizDate: String? = "", //销售单上的名称
    var inventoryLotId:Long = 0,   //库存批次id
    var actualWeight: BigDecimal = BigDecimal.ZERO,
    var actualCount: BigDecimal = BigDecimal.ZERO, //1或者0.5
//    var pigFlag: Boolean = false,
    var lotCtrl: Boolean = false,
    var originalItemCutProduct: Boolean = false,//销售详单上的
    var useParent: Boolean = false,//是否使用母件
    var createTime:String = DateUtil.getDate_hms(),
    var orderItemSaleId:Long?=null,
    var orderSaleId:Long?=null,
    var storageId:Long?=null,
):Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),                    // lotNo
//        BigDecimal(parcel.readString() ?: "0"), // baseOnHandQty
//        BigDecimal(parcel.readString() ?: "0"), // auxOnHandQty
        parcel.readString(),                    // productName
        parcel.readString(),                    // productCode
        parcel.readString(),                    // productCode
        parcel.readString(),                    // productCode
        parcel.readLong(),                      // inventoryLotId
        BigDecimal(parcel.readString() ?: "0"), // actualWeight
        BigDecimal(parcel.readString() ?: "0"), // actualCount
//        parcel.readByte() != 0.toByte(),        // pigFlag
        parcel.readByte() != 0.toByte(),        //
        parcel.readByte() != 0.toByte(),        //
        parcel.readByte() != 0.toByte(),        //
        parcel.readString() ?: DateUtil.getDate_hms(), // createTime
        parcel.readValue(Long::class.java.classLoader) as? Long, // orderItemSaleId
        parcel.readValue(Long::class.java.classLoader) as? Long, // orderItemSaleId
        parcel.readValue(Long::class.java.classLoader) as? Long // orderItemSaleId
    )
    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(lotNo)
//        parcel.writeString(baseOnHandQty.toString())
//        parcel.writeString(auxOnHandQty.toString())
        parcel.writeString(productName)
        parcel.writeString(productCode)
        parcel.writeString(originalProductCode)
        parcel.writeString(bizDate)
        parcel.writeLong(inventoryLotId)
        parcel.writeString(actualWeight.toString())
        parcel.writeString(actualCount.toString())
//        parcel.writeByte(if (pigFlag) 1 else 0)
        parcel.writeByte(if (lotCtrl) 1 else 0)
        parcel.writeByte(if (originalItemCutProduct) 1 else 0)
        parcel.writeByte(if (useParent) 1 else 0)
        parcel.writeString(createTime)
        parcel.writeValue(orderItemSaleId)
        parcel.writeValue(orderSaleId)
        parcel.writeValue(storageId)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<ItemSaleDetail> {
        override fun createFromParcel(parcel: Parcel): ItemSaleDetail {
            return ItemSaleDetail(parcel)
        }

        override fun newArray(size: Int): Array<ItemSaleDetail?> {
            return arrayOfNulls(size)
        }
    }

}
