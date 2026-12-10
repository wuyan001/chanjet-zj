package com.lans.sorting.bean

import android.os.Parcel
import android.os.Parcelable
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey
import com.alibaba.fastjson.annotation.JSONField
import java.math.BigDecimal

@Entity(
    tableName = "order_item_sale",
    foreignKeys = [
        ForeignKey(
            entity = OrderSaleBean::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(name = "index1", value = ["orderId"])]
)
data class OrderItemSaleBean(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var productName: String? = "",//食品名称
    var productCode: String? = "",//食品编码
    var productSpecNo: String? = "",//规格
    var productBaseUomName: String? = "",//下订单的单位--主单位-------------------2斤
    var transUomName: String? = "",//下订单的单位--辅单位----双单位中的第二个单位-----1条
    var trans2UomName: String? = "",//下订单的单位--辅单位----双单位中的第二个单位-----1条
    var orderId: Long = -1,//订单id
    var listPrice: Double = 0.0,//价格
    var index2: Long? = 0L, // 在今天的单据中的排序----依据客户来排序---同一个客户是一个顺序
    var transQty: Double? = 0.0,//订单量-----------下单1件(比例是40 斤)-----
    var vAvailSalesBaseQty: Double? = 0.0,//基准数量--最小单位的数量
    var trans2Qty: Double? = 0.0,//订单量-----------具体订货量---1件--这里就是40斤
    var comments: String? = "",//备注--下单时的备注
    var bizDate: String? = "",//单据时间
    var soldToCustName: String? = "",//客户名称
    var soldToCustCode: String? = "",//客户编码
    var goodsCategory: String? = "",//货品类别
    var warehouseName: String? = "",//仓库
    var ratio:String? = "1",//双单位时--比例关系

    var money: Double = 0.0,//金额
    var jp: String? = "",//简拼

    @JSONField(name = "isLive")
    var isLive: Boolean = false,//是否是活物

    @JSONField(name = "isWeigh")
    var isWeigh: Boolean = true,//是否称重

    var image64: String? = "",//图片文件

    var subids: String? = "", //关联的子id----蓝石自用


    var pathName: String? = "", //路线
    var finishTime: String? = null, //完成时间
    var workerName: String? = null, //分拣员
    var numberOfPackages: String? = "1——1", //包裹数
    var totalActualWeightCount: String? = null, //累计后总的重量



    var actualQuantity: Double? = 0.0, //分拣的数量
    var actualWeight: Double? = 0.0, //分拣的重量

    var hasDoubleUnit: Boolean = false,  //既要重量又要数量---双单位就是要称重的

//    var pigFlag: Boolean = false,//是否是白条
    var lotCtrl: Boolean = false,//是否是批号管理
    var cutProduct: Boolean = false,//是否是分割品
    @Ignore
    var orderSale: OrderSaleBean? = null,
    @Ignore
    var list_details: List<ItemSaleDetail>? = null,
    @Ignore
    var list_storage: List<StorageBean>? = null

) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readLong(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readLong(),
        parcel.readDouble(),
        parcel.readValue(Long::class.java.classLoader) as? Long,
        parcel.readValue(Double::class.java.classLoader) as? Double,
        parcel.readValue(Double::class.java.classLoader) as? Double,
        parcel.readValue(Double::class.java.classLoader) as? Double,
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readDouble(),
        parcel.readString(),
        parcel.readByte() != 0.toByte(),
        parcel.readByte() != 0.toByte(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readValue(Double::class.java.classLoader) as? Double,
        parcel.readValue(Double::class.java.classLoader) as? Double,
        parcel.readByte() != 0.toByte(),
//        parcel.readByte() != 0.toByte(),
        parcel.readByte() != 0.toByte(),
        parcel.readByte() != 0.toByte(),
        orderSale = parcel.readParcelable(OrderSaleBean::class.java.classLoader),
        parcel.createTypedArrayList(ItemSaleDetail),
        parcel.createTypedArrayList(StorageBean)
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeLong(id)
        parcel.writeString(productName)
        parcel.writeString(productCode)
        parcel.writeString(productSpecNo)
        parcel.writeString(productBaseUomName)
        parcel.writeString(transUomName)
        parcel.writeString(trans2UomName)
        parcel.writeLong(orderId)
        parcel.writeDouble(listPrice)
        parcel.writeValue(index2)
        parcel.writeValue(transQty)
        parcel.writeValue(vAvailSalesBaseQty)
        parcel.writeValue(trans2Qty)
        parcel.writeString(comments)
        parcel.writeString(bizDate)
        parcel.writeString(soldToCustName)
        parcel.writeString(soldToCustCode)
        parcel.writeString(goodsCategory)
        parcel.writeString(warehouseName)
        parcel.writeString(ratio)
        parcel.writeDouble(money)
        parcel.writeString(jp)
        parcel.writeByte(if (isLive) 1 else 0)
        parcel.writeByte(if (isWeigh) 1 else 0)
        parcel.writeString(image64)
        parcel.writeString(subids)
        parcel.writeString(pathName)
        parcel.writeString(finishTime)
        parcel.writeString(workerName)
        parcel.writeString(numberOfPackages)
        parcel.writeString(totalActualWeightCount)
        parcel.writeValue(actualQuantity)
        parcel.writeValue(actualWeight)
        parcel.writeByte(if (hasDoubleUnit) 1 else 0)
//        parcel.writeByte(if (pigFlag) 1 else 0)
        parcel.writeByte(if (lotCtrl) 1 else 0)
        parcel.writeByte(if (cutProduct) 1 else 0)
        parcel.writeParcelable(orderSale, flags)
        parcel.writeTypedList(list_details ?: emptyList())
        parcel.writeTypedList(list_storage ?: emptyList())

    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<OrderItemSaleBean> {
        override fun createFromParcel(parcel: Parcel): OrderItemSaleBean {
            return OrderItemSaleBean(parcel)
        }

        override fun newArray(size: Int): Array<OrderItemSaleBean?> {
            return arrayOfNulls(size)
        }
    }
}
































