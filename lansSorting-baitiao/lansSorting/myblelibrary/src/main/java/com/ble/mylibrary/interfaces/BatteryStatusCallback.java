package com.ble.mylibrary.interfaces;

/**
 * author: lsg
 * date: On 2020/2/5
 */
@FunctionalInterface
public interface BatteryStatusCallback {
      void  callback(boolean isCharge, double voltage, String voltage_percent);

}
