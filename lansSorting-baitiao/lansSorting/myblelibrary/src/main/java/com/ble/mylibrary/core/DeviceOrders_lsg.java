package com.ble.mylibrary.core;

/**
 * author: lsg
 * date: On 2020/2/5
 * 去皮/置零
 * a.置零:置零超范围了
 */
public class DeviceOrders_lsg {
    public static String order_s_stable = "a";//稳定信号
    public static String order_s_no_stable = "n";//不稳定信号
    public static String order_s_zerolight = "ZB";//零点指示灯开
    public static String order_s_no_zerolight = "zB";//零点指示灯关
    public static String order_s_peellight = "TB";//去皮指示灯开
    public static String order_s_no_peellight = "tB";//去皮指示灯关

    public static String orders_s_succ_zhipi = "xx";//设置去皮量成功
    public static String order_s_faild_zhipi_1 = "0E";//设置去皮量失败,有称重皮存在,添加数字皮失败
    public static String order_s_faild_zhipi_2 = "1E";//设置去皮量失败,有数字皮存在,添加称重皮失败
    public static String order_s_faild_zhipi_3 = "2E";//设置去皮量失败,重量不稳定,添加数字皮失败
    public static String order_s_faild_zhipi_4 = "3E";//设置去皮量失败,负零点不能去皮
    public static String order_s_faild_zhipi_5 = "4E";//设置去皮量失败,去皮超范围
    public static String order_s_faild_zhipi_6 = "5E";//设置去皮量失败,本身就是零点


    public static String orders_s_takeaway = "EKAT";//外卖订单标志



    public static String orders_s_succ_zero = "TZR";//置零成功
    public static String orders_s_faild_zero = "FZR";//置零失败---可多种情况
    public static String orders_s_succ_peel = "CTR";//去皮成功
    public static String orders_s_faild_peel = "FTR";//去皮失败---可多种情况

    public static String orders_s_succ_clear_peel = "TPCR";//清除皮重成功
    public static String orders_s_faild__clear_peel = "FPCR";//清除皮重失败

    public static String orders_s_succ_animal = "AKO";//动物模式设置成功
    public static String orders_s_faild_animal = "xx";//动物模式设置失败---可多种情况
    public static String orders_s_succ_blance = "aKO";//蔬菜模式设置成功
    public static String orders_s_faild_blance = "xx";//蔬菜模式设置失败---可多种情况
    public static String orders_s_animal = "AM";//查询称重模式,为动物模式
    public static String orders_s__blance = "aM";//查询称重模式,为蔬菜模式

    public static String orders_s__succ_resetname = "1NKO";//重置名称成功
    public static String orders_s__faild_resetname = "2NKO";//重置名称失败

    public static String orders_s_rang_60 = "1PB";//获取电子秤量程和最大去皮量----60kg
    public static String orders_s_rang_150 = "2PB";//获取电子秤量程和最大去皮量----150kg
    public static String orders_s_rang_300 = "3PB";//获取电子秤量程和最大去皮量----300kg

    public static String orders_s_doint = "DM";//获取小数位  原值  md2---2dm


    public static String orders_s_succ_sleep = "xxx";//设置休眠成功
    public static String orders_s_faild_sleep = "xxx";//设置休眠失败


    public static String orders_s_status_wait = "<B";//待机中
    public static String orders_s_status_overload = "9B";//过载
    public static String orders_s_status_bearload = "UL";//负重
    public static String orders_s_status_work1 = "aW";//工作
    public static String orders_s_status_work2 = "nW";//工作

    public static class Orders {
        public static String order_range_peel = "BN\r\n";//获取量程和最大允许去皮量
        public static String order_wakeup = "BV\r\n";//切换页面,唤醒称发送数据
        public static String order_mode_animal = "A";//切换为动物模式
        public static String order_mode_animal_n = "BAni";//切换为动物模式
        public static String order_mode_blance = "a";//切换为一般模式
        public static String order_mode_blance_n = "Bani";//切换为一般模式
        public static String order_query_mode = "QM";//查询当前称重模式
        public static String order_query_mode_n = "BQM";//查询当前称重模式
        public static String order_clear_peel = "CP";//清除皮重
        public static String order_zero = "Z\r\n";//置零
        public static String order_zero_n = "BZero\r\n";//置零
        public static String order_peel = "T\r\n";//去皮
        public static String order_peel_n = "BTare\r\n";//去皮
        public static String order_resetname = "BN:";//重置名称
        public static String orders_s_succ_takeaway = "Yt";//外卖订单上传成功
        public static String orders_s_failed_takeaway = "Yf";//外卖订单上传失败
        public static String order_bd_start = "BCAL";//启动标定---提出申请


        public static String order_update_txp = "xxx";//修改发射功率



        public static String order_sleep1 = "BY1:";//设置称休眠时间----不休眠
        public static String order_sleep2 = "BY2:";//设置称休眠时间----15s
        public static String order_sleep3 = "BY3:";//设置称休眠时间----20s
        public static String order_sleep4 = "BY4:";//设置称休眠时间----25s


        public static String order_reseversion = "BVer:";//请求版本号

    }

    public static String  device_flag = "flag_disconnect";

    public static boolean devices_status = false;
    public final static String bleName = "LANSBLE";
    public final static String bleName2 = "BLE";
    public final static String bleName3 = "BR";
    public static String bleAddress = "";

    public static final String flag_work = "RT";//工作
    public static final String flag_overloading = "--OL--";//超载
    public static  final String flag_disconnect = "--BK--";//断开
    public static  final String flag_bearload = "--UL--";//负重---开机后取掉秤盘
    public static  final String flag_takeaway = "--TA--";//标志外卖外卖
}
