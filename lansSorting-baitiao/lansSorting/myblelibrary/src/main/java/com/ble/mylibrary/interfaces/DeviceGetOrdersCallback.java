package com.ble.mylibrary.interfaces;

/**
 * author: lsg
 * date: On 2020/2/5
 */
public interface DeviceGetOrdersCallback extends DeviceOrdersCallback{
    /**
     * 写入失败
     */
    void err(int state);




}
