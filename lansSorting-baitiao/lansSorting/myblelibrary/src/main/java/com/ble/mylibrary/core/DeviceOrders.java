package com.ble.mylibrary.core;

/**
 * author: lsg
 * date: On 2020/2/5
 * 去皮/置零
 * a.置零:置零超范围了
 */
public class DeviceOrders{

    public static String order_s_stable = "a";//稳定信号
    public static String order_s_no_stable = "n";//不稳定信号
    public static String order_s_zerolight = "ZB";//零点指示灯开
    public static String order_s_no_zerolight = "zB";//零点指示灯关
    public static String order_s_peellight = "TB";//去皮指示灯开
    public static String order_s_no_peellight = "tB";//去皮指示灯关

    public static String orders_s_doint = "DM";//获取小数位  原值  md2---2dm
    public static String orders_s_takeaway = "EKAT";//外卖订单标志

    public static String orders_s_status_wait = "<B";//待机中
    public static String orders_s_status_overload = "9B";//过载
    public static String orders_s_status_bearload = "UL";//负重
    public static String orders_s_status_work1 = "aW";//工作
    public static String orders_s_status_work2 = "nW";//工作

    public static String orders_s_usb_heart = "Busb";//usb发送的心跳-------收不到心跳---认为数据线有问题
    public static String orders_s_usb_rheart = "Rusb";//usb时,接收的心跳

    public static boolean device_data_isError = false;
    public static boolean device_usb_heart = false; //是否收到了usb发过来的心跳
    public final static String bleName = "LANSBLE";
    public final static String bleName2 = "BLE";
    public final static String bleName3 = "BR";
    public final static String bleName4 = "SCALE";
    public static String bleAddress = "";

    public static  final int flag_connect_succ =1;//连接成功
    public static  final int flag_connect_faild =2;//连接失败
    public static  final int flag_connect_bluetooth_faild =22;//蓝牙适配器问题
    public static  final int flag_conflict_usb =21;//连接失败----有usb连接---拒绝ble连接
    public static  final int flag_disconnect_activited =3;//主动断开
    public static  final int flag_disconnect_accident =31;//意外断开
    public static  final int flag_disconnect_nousb =32;//未测到usb
    public static  final int flag_disconnect_nochannel =33;//usb打开了,但是数据线有问题---测不到心跳
    public static final int flag_overloading = 4;//超载
    public static  final int flag_bearload = 5;//负重---开机后取掉秤盘
    public static  final int flag_takeaway = 6;//标志外卖外卖
    public static final int flag_work = 7;//工作

    public static int device_data_status = flag_disconnect_activited;



}
