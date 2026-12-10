package com.ble.mylibrary.interfaces;

/**
 * author: lsg
 * date: On 2020/2/4
 */
public class WeightDataCallBack {
     public   void  data_s(String data, boolean isStable, boolean isZeroLight, boolean isPellLight, PeelMode peelMode){}
     public  void data_d(double data,boolean isStable,boolean isZeroLight,boolean isPellLight,PeelMode peelMode){}
     public void status(DeviceStatus status){}
     public int rssi;
}
