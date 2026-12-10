package com.ble.mylibrary.entity;

import android.bluetooth.BluetoothDevice;
import android.hardware.usb.UsbDevice;

/**
 * 当前类无用
 */
public class DeviceEntity {
    private BluetoothDevice bluetoothDevice;
    private UsbDevice usbDevice;
    private String type;
    public DeviceEntity(BluetoothDevice bluetoothDevice,String type) {
        this.bluetoothDevice = bluetoothDevice;
        this.type = type;
    }

    public DeviceEntity(UsbDevice usbDevice,String type) {
        this.usbDevice = usbDevice;
        this.type = type;
    }

    public BluetoothDevice getBluetoothDevice() {
        return bluetoothDevice;
    }

    public UsbDevice getUsbDevice() {
        return usbDevice;
    }

    public String getType() {
        return type;
    }
}
