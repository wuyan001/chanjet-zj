package com.lans.sorting.dto

import android.os.Parcel
import android.os.Parcelable

data class OptionsBean (
    var bizDate:String?="",
    var customerName:String?="全部客户",
    var path:String?="全部路线",
    var sortState:String?="全部状态", //0:全部     1:待分拣(未开始)  2: 分拣中   3:已分拣
    var bp:String? = "全部计量",// 0:全部 1:标品   2:非标品
):Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString()
    ) {
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(bizDate)
        parcel.writeString(customerName)
        parcel.writeString(path)
        parcel.writeString(sortState)
        parcel.writeString(bp)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<OptionsBean> {
        override fun createFromParcel(parcel: Parcel): OptionsBean {
            return OptionsBean(parcel)
        }

        override fun newArray(size: Int): Array<OptionsBean?> {
            return arrayOfNulls(size)
        }
    }
}