package com.ble.mylibrary.common;

/**
 * Created by lsg on 2018/2/28.
 * ble异常Code
 */

public enum BleExceptionCode {
    TIMEOUT,             //超时
    CONNECT_ERR,         //连接异常
    BLUTETOOTHADAPTER_ERR,         //蓝牙适配器异常
    UUID_ERR,            //uuid异常--非法设备
    GATT_ERR,            //gatt异常
    INITIATED_ERR,       //初始化异常
    ORTHER_ERR;          //其他异常
}
