package com.ble.mylibrary.interfaces;

import android.content.Context;
import android.content.SharedPreferences;


public class PrefUtils {

    private static String flag_address = "flag_address";
    public  static void putAddress(Context context, String value) {
        SharedPreferences sp = context.getSharedPreferences("lsconfig", Context.MODE_PRIVATE);
        sp.edit().putString(flag_address, value).apply();
    }
    public static String getAddress(Context context) {
        SharedPreferences sp = context.getSharedPreferences("lsconfig", Context.MODE_PRIVATE);
        return sp.getString(flag_address, "");
    }
    public  static void remove(Context context) {
        SharedPreferences sp = context.getSharedPreferences("lsconfig", Context.MODE_PRIVATE);
        sp.edit().remove(flag_address).apply();
//        SwitchPresenter.requestAddress(context);
    }
}
