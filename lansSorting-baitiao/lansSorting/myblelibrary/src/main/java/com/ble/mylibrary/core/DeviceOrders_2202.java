package com.ble.mylibrary.core;

/**
 * author: lsg
 * date: On 2020/2/5
 * 
 * 特别注意: 以前的版本没有返回值---置零,去皮
 * 1.有些功能只在版本2中拥有
 * 旧版本没有功能
 * a:清皮没有
 * b:标定没有
 * c:设置功率没有
 * d:设置睡眠没有
 * e:设置名称没有
 * f:动物模式没有
 * g:查询版本号没有
 * 
 * 2.获取最大量程与去皮量-----都去掉了
 */
public class DeviceOrders_2202 {
    
    public static String orders_s_succ = "OK";//成功
    public static String orders_s_error = "ERR";//失败

    //======================1.计量==================================
    //a.置零
    public static String orders_s_faild_zero1 = "ERR5";//有皮重不允许置零
    public static String orders_s_faild_zero2 = "ERR6";//置零超出范围
    //b.去皮
    public static String orders_s_faild_peel1 = "ERR3";//零点错误报警
    public static String orders_s_faild_peel2 = "ERR4";//超过去皮范围
    public static String orders_s_faild_peel3 = "ERR2";//有数字皮,不可去称重皮
    public static String orders_s_faild_peel4 = "ERR0";//重量不稳定
    //c.电子皮
    public static String order_s_faild_zhipi_1 = "ERR1";//有称重皮存在,添加数字皮失败
    public static String order_s_faild_zhipi_2 = "ERR0";//重量不稳定,添加数字皮失败
    public static String order_s_faild_zhipi_3 = "ERR3";//零点错误报警
    public static String order_s_faild_zhipi_4 = "ERR4";//去皮超范围

    
    public static String orders_s_faild__clear_peel = "xxx";//清除皮重失败---有争议
    
    
    //2.查询--版本号以V打头返回
    public static String orders_s_animal0 = "0AM";//查询称重模式,为动物模式---单一模式,不可切换
    public static String orders_s_animal1 = "1AM";//查询称重模式,为动物模式---双模式,可以切换
    public static String orders_s__blance0 = "0aM";//查询称重模式,为蔬菜模式
    public static String orders_s__blance1 = "1aM";//查询称重模式,为蔬菜模式

    
    
    
   //3.设置
    public static String orders_s_faild_animal = "xx";//动物模式设置失败---可多种情况
    public static String orders_s_faild_blance = "xx";//蔬菜模式设置失败---可多种情况
    public static String orders_s__succ_resetname = "OKN1";//重置名称第一步成功----代表收到重置名称指令
    public static String orders_s__succ_resetname2 = "OKN2";//重置名称第二步成功-----代表收到蓝牙名称成功
    public static String orders_s__faild_power = "xx";//设置功率失败
    public static String orders_s_faild_sleep = "xxx";//设置休眠失败


    public static String orders_s_doint = "Dot";//获取小数位  原值  md2---2dm------先搁置




  


    public static class Orders {
        //1.查询
        public static String order_query_mode = "BQ01";//查询当前称重模式
        public static String order_request_initinfo = "BQ02";//查询初始化信息---版本号,小数点等
        public static String order_request_maxqupi = "BQ06t";//查询最大去皮量
//        public static String order_request_maxweight = "BQ05";//查询最大量程
        public static String order_request_maxweight = "BQ05MAX";//查询最大量程
        public static String order_request_zerospeed = "BQ06s";//零点跟踪速度
        public static String order_request_zerorange = "BQ06z";//零点范围
        public static String order_request_sensortype = "BQ04";//传感器类型
        //2.设置
        public static String order_mode_animal = "BS01#A";//切换为动物模式
        public static String order_mode_blance = "BS01#a";//切换为一般模式---默认
        public static String order_mode_high = "BS01#H";//切换为高精度模式
       // public static String order_mode_reset = "BS01#h";//切换为一般模式---默认
        public static String order_mode_dafen = "BS01#W";//切换为大风模式
        public static String order_mode_toukuang = "BS01#S";//切换为投框模式


        public static String order_resetname = "BS02";//重置名称
        public static String order_power_0 = "BS03#0";//修改发射功率------------(-8)-----越大功率越强
        public static String order_power_1 = "BS03#1";//修改发射功率------------(-4)
        public static String order_power_2 = "BS03#2";//修改发射功率------------(+0)
        public static String order_power_3 = "BS03#3";//修改发射功率------------(+4)
        public static String order_sleep1 = "BS04#1";//设置称休眠时间-----10s
        public static String order_sleep2 = "BS04#2";//设置称休眠时间----15s
        public static String order_sleep3 = "BS04#3";//设置称休眠时间----20s
        public static String order_sleep4 = "BS04#4";//设置称休眠时间----25s



        public static String order_s_sensortype = "BS07#%s";//设置传感器类型
        public static String order_s_maxtare = "BS09t%s";//设置最大去皮量
        public static String order_s_maxzero = "BS09z%s";//设置零点范围
        public static String order_s_zerospeed = "BS09sp%s";//设置零点速度
        //3.计量
        public static String order_peel = "BJ01";//去皮
        public static String order_zero = "BJ02";//置零
        public static String order_dz_peel = "BJ03#%s";//设置电子皮---需要拼接
        public static String order_clear_peel = "BJ04";//清除皮重
        //4.标定
        public static String order_bd_start = "BD01";//启动标定---提出申请
        public static String order_bd_fama = "BD02#";//标定砝码值---需要拼接
       //5.业务

    }

    public static class SysTemOrders{
        public static String order_call_regex_xianxing = "^a\\d{2}b\\d{2}c\\d{2}d\\d{2}(e\\d{2}f\\d{2})?$";//线性补偿参数查询
        public static String order_call__zero = "Zero=";//零点查询




        public static String order_q_xianxing = "BQ03";//线性补偿参数查询
        public static String order_q_chuangangqi = "BQ04";//传感器型号查询
        public static String order_q_zero = "BQ05zer";//零点查询
//        public static String order_s_mode_allow = "BS05#1";//允许模式切换--2202版本以前
        public static String order_s_mode_allow = "BS05#M";//允许模式切换---测试
//        public static String order_s_model_allow_dis = "BS05#2";//不允许模式切换-2202版本以前
        public static String order_s_model_allow_dis = "BS05#m";//不允许模式切换
        public static String order_s_unit_allow = "BS05#3";//允许单位切换---公斤与市斤切换
        public static String order_s_unit_allow_dis = "BS05#4";//不允许单位切换---公斤与市斤切换
        public static String order_s_xianxing = "BS06#%s";//写入线性补偿参数


    }

























}
