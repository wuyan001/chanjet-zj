package com.lsg.yongyou.utils;

import cn.hutool.core.date.DateUtil;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtils {
    public static Date string2date(String date) {
        SimpleDateFormat format = new  SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);
        try {
          return   format.parse(date);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }
    public static Date string2date2(String date) {
        SimpleDateFormat format = new  SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);
        try {
            return   format.parse(date);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

    public  static String get_hms(){
        SimpleDateFormat format = new  SimpleDateFormat("yyyyMMddHHmmss", Locale.CHINA);
        return format.format(new Date());
    }
    public static String long2String(long millstime){
        Date date = new Date(millstime);
        SimpleDateFormat format = new SimpleDateFormat("yy-MM-dd HH:mm", Locale.CHINA);
        return  format.format(date);
    }
    public  static String get_hms2(){
        SimpleDateFormat format = new  SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA);
        return format.format(new Date());
    }
    public  static String get_ymd(){
        SimpleDateFormat format = new  SimpleDateFormat("yyyy-MM-dd", Locale.CHINA);
        return format.format(new Date());
    }
    public  static String get_ymd2(){
        SimpleDateFormat format = new  SimpleDateFormat("yyyyMMdd", Locale.CHINA);
        return format.format(new Date());
    }


    public  static String get_hms3(){
        SimpleDateFormat format = new  SimpleDateFormat("HHmmss", Locale.CHINA);
        return format.format(new Date());
    }
}
