package com.ble.mylibrary.interfaces;

import com.ble.mylibrary.impl.ScanCallbackImpl;

/**
 * Created by lsg on 2018/2/26.
 * 扫描回调类
 */

public abstract class ScanCallback extends ScanCallbackImpl {
    public static int ble_errcode_bledisable = 0x01;//不支持ble设备
    public static int ble_errcode_bluetoothdisable = 0x02;//蓝牙损坏
    public static int ble_errcode_openblue = 0x03;//需要打开蓝牙


}
































