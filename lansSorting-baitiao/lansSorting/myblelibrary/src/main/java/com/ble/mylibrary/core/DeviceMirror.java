package com.ble.mylibrary.core;

import android.bluetooth.BluetoothDevice;

/**
 * Created by lsg on 2018/2/27.
 * 设备镜像(连接设备成功后,返回的设备信息模型)
 */

public class DeviceMirror {
    private final DeviceMirror deviceMirror;
    private final BluetoothDevice bluetoothLeDevice;//基础设备信息


    public DeviceMirror(BluetoothDevice bluetoothLeDevice) {
        deviceMirror = this;
        this.bluetoothLeDevice = bluetoothLeDevice;
    }

}
