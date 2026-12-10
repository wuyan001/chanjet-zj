package com.ble.mylibrary.utils;

import android.util.Log;

public class LogUtils {
    private static String key = "lans";
    private static boolean debug = false;
    public static void  i(String data){
        if (debug){
            Log.i(key, data);
        }
    }
    public static void  i(String key,String data){
        if (debug){
            Log.i(key, data);
        }
    }
    public static  void setDebug(boolean debug2){
        debug = debug2;
    }
}
