package com.ble.mylibrary.common;

/**
 * Created by lsg on 2018/5/30.
 */

public class UUid {
    //设备服务
    public static final String uuid_service_s = "6e400001-b5a3-f393-e0a9-e50e24dcca9e";
    //宏佳
    public static final String uuid_service_s2 = "6e400001-b5a3-f393-e0a9-e50e24dcca9e";
    public static final String uuid_service_s3 = "0000fff0-0000-1000-8000-00805f9b34fb";
    //通知特征(其实有了特征就可以反推出服务了)
    public static final String uuid_characteristisc_notify = "6e400003-b5a3-f393-e0a9-e50e24dcca9e";
    //宏佳
    public static final String uuid_characteristisc_notify2 = "6e400002-b5a3-f393-e0a9-e50e24dcca9e";
    public static final String uuid_characteristisc_notify3 = "0000fff3-0000-1000-8000-00805f9b34fb";
   //写特征
    public static final String uuid_characteristisc_write = "6e400002-b5a3-f393-e0a9-e50e24dcca9e";
    //宏佳
    public static final String uuid_characteristisc_write2 = "6e400003-b5a3-f393-e0a9-e50e24dcca9e";
    public static final String uuid_characteristisc_write3 = "0000fff3-0000-1000-8000-00805f9b34fb";
    //描述符---一般不变--也很少用(不用也可以)
    public static final String uuid_descripe_s = "00002902-0000-1000-8000-00805f9b34fb";//一般不变


    //读通道---专门用来读的通道---此项目中没有使用到读的通道
    //public static final String uuid_characteristisc_read = "6e400003-b5a3-f393-e0a9-e50e24dcca9e";
}
