package com.lsg.yongyou.config;

import java.util.List;

public class Constant {
    public static String[] annos = {
            "/register",
            "/error", //应用层--没处理异常时,会将错误上报给tomcat---tomcat会自动访问--应用层的/error--所以这里需要放行
            "/test/**",
            "/weight/**",//电子秤app--不进行验证
            "logout",
            "login",
            "/yy/**", //用友的
            "/xcx/purchase/getItemContentFromQr",  //用于扫描二维码--获取信息--没有token的
            "xcx/rpc/**",//小程序--说明书
            "/unAuth",
            "**.html",
            "**.txt",//用友的校验文件
            "/refreshToken",
            ".css",
            "**.css",
            ".js",
            "**.xlsx",
            "**.js",
            "/favicon.ico",
    };

    /**
     * 这些日期是--本身系统token的日期--不是用友本身的token
     */
    public final static long   token_expires_time = 1000*60*60*12; //12个小时
//    public final static long   token_expires_time = 1000*10; //10s
    public final static long   token_refresh_expires_time = 2*token_expires_time; //rereshetoken的过期时间---24小时

    public final static  String default_password = "123456";

    public static final String default_admin_custcode = "admin";
    public static final String productName_pig_like = "批发-白条";
//    public static final List<String> list_pigs = List.of(
//            "白条",
//            "去前段白条",
//            "去后段白条",
//            "前段白条(带脚前腿)",
//            "中段白条",
//            "后段白条(带脚后腿）");

}
