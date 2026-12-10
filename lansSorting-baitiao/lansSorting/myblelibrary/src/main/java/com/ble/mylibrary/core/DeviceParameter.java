package com.ble.mylibrary.core;

/**
 * Created by lsg on 2017/12/4.
 */

public class DeviceParameter {

    public static int POINT_NUM = 2;//小数位
    public static boolean isCharge = false;
    public static double voltage =  -1 ;
    public static String voltage_percent = "";
    public static String usb_device_productName = "Scale_USBdata";
    public static String usb_device_battery_productName = "BT_USBdata";
    public static String  ble_version = "V000";
    public static int ble_version_curr_int = 0; //0为旧版本---没有返回版本号的为旧版本
    public static int ble_verson_2201 = 2201; //2201对应的也是最早的sdk版本(设备做了兼容)
    public static int ble_verson_2202 = 2202;
    public static int ble_verson_2207 = 2207;
    public static String ble_linear_args = "a0b0c0d0";//设备的线性补偿参数
    public static  void reset(){
        POINT_NUM = 2;
        isCharge = false;
        voltage = -1;
        voltage_percent = "";
        ble_version="V000";
        ble_version_curr_int= 0;
        ble_linear_args="a0b0c0d0";
    }
}


































