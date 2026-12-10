package com.ble.mylibrary.exception;

import android.bluetooth.BluetoothGatt;

import com.ble.mylibrary.common.BleExceptionCode;

/**
 * Created by lsg on 2018/2/28.
 * 连接异常类
 */

public class ConnectionException extends BleException {
    private BluetoothGatt gatt;
    private int status;

    public ConnectionException(BluetoothGatt gatt, int status) {
        super(BleExceptionCode.CONNECT_ERR, "连接异常");
        this.gatt = gatt;
        this.status = status;
    }

    public BluetoothGatt getGatt() {
        return gatt;
    }

    public void setGatt(BluetoothGatt gatt) {
        this.gatt = gatt;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "ConnectionException{" +
                "gatt=" + gatt +
                ", status=" + status +
                '}';
    }
}
