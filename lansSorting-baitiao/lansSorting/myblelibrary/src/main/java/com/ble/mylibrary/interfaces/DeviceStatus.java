package com.ble.mylibrary.interfaces;

/**
 * author: lsg
 * date: On 2020/2/5
 */
public enum  DeviceStatus {
    STATE_DEVICE_DEFAULT("工作"),STATE_DEVICE__STDBY("待机"), STATE_DEVICE__OVERLOAD("超载"),
    STATE_DEVICE__UNKNOWN("未知");
    DeviceStatus(String status) {
    }
}
