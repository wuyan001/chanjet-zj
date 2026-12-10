package com.ble.mylibrary.interfaces;

/**
 * Created by lsg on 2018/2/26.
 */

public interface ReceviCallback {
     void onRecive(byte[] value);
     void onRssi(int rssi);
}
