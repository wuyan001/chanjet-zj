package com.ble.mylibrary.core;

/**
 * author: lsg
 * date: On 2020/2/5
 */
public class DeviceOrders_1 {
    public static String order_wakeup = "BV\r\n";//切换页面,唤醒称发送数据
    public static String order_zero = "Z\r\n";//置零
    public static String order_zero2 = "BZero\r\n";//置零

    public static String order_peel = "T\r\n";//去皮
    public static String order_peel2 = "BTare\r\n";//去皮

    public static String order_clear_peel = "CP";//清皮
    public static String order_zp = "B%sp";//设置电子批

    public static String orders_s_succ_zero = "TZR";//置零成功
    public static String orders_s_faild_zero = "FZR";//置零失败---可多种情况
    public static String orders_s_succ_peel = "CTR";//去皮成功
    public static String orders_s_faild_peel = "FTR";//去皮失败---可多种情况
    public static String orders_s_succ_clear_peel = "TPCR";//清除皮重成功
    public static String orders_s_faild__clear_peel = "FPCR";//清除皮重失败



    public static String order_s_zp_failed1 = "E0";//有称重皮存在,添加数字皮失败
    //public static String order_s_zp_failed2 = "1E";//有数字皮存在,添加称重皮失败
    public static String order_s_zp_failed3 = "E2";//重量不稳定,添加数字皮失败
   // public static String order_s_zp_failed4 = "3E";

}
