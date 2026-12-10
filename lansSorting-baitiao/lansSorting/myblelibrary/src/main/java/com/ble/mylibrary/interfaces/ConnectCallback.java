package com.ble.mylibrary.interfaces;

import android.bluetooth.BluetoothDevice;

import com.ble.mylibrary.exception.BleException;

/**
 * Created by lsg on 2018/2/26.
 * 不再进行重连后的回调
 */

public interface ConnectCallback {
    void onSuccess(BluetoothDevice mBluetoothDevice);
    void onFaild(BleException exception);//失败的多种原因
    void onDisconnect(boolean isActiveDisconnect);
}
