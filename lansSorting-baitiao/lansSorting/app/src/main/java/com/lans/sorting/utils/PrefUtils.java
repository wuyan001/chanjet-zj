package com.lans.sorting.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.lans.sorting.MainApp;

import java.util.ArrayList;
import java.util.List;

/**
 * 对SharePreference的封装
 *
 * @author admin
 */
public class PrefUtils {

    private static PrefUtils spUtils;

    public PrefUtils() {

    }

    public static PrefUtils getInstance() {
        if (spUtils == null) {
            synchronized (PrefUtils.class) {
                if (spUtils == null) {
                    spUtils = new PrefUtils();
                }
            }
        }
        return spUtils;

    }
    public void putLong( String key, Long value) {
        SharedPreferences sp = MainApp.context.getSharedPreferences("config",
                Context.MODE_PRIVATE);
        sp.edit().putLong(key, value).commit();

    }
    public  long getLong(String key, long defValue) {
        SharedPreferences sp = MainApp.context.getSharedPreferences("config",
                Context.MODE_PRIVATE);
        return sp.getLong(key, defValue);
    }
    public  void putBoolean( String key, boolean value) {
        SharedPreferences sp = MainApp.context.getSharedPreferences("config",
                Context.MODE_PRIVATE);//只能本程序使用,后续写入内容会覆盖前面内容
        sp.edit().putBoolean(key, value).commit();
    }

    public  boolean getBoolean(String key, boolean defValue) {
        SharedPreferences sp = MainApp.context.getSharedPreferences("config",
                Context.MODE_PRIVATE);
        return sp.getBoolean(key, defValue);
    }

    /**
     * Context.MODE_APPEND
     * 是对文件用的,---是指文件可以先被读取出来,然后再往文件中追加数据
     */
    public  void putString(String key, String value) {
        SharedPreferences sp = MainApp.context.getSharedPreferences("config",
                Context.MODE_PRIVATE);
        sp.edit().putString(key, value).commit();
    }

    public  void putString_appened(String key, String value) {
        SharedPreferences sp = MainApp.context.getSharedPreferences("config",
                Context.MODE_PRIVATE);
        String pre_str = getString(key, "");
        sp.edit().putString(key, pre_str + value).apply();
    }

    public  String getString(String key, String defValue) {
        SharedPreferences sp = MainApp.context.getSharedPreferences("config",
                Context.MODE_PRIVATE);//可以追加内容
        return sp.getString(key, defValue);
    }

    public  void putInt(String key, int value) {
        SharedPreferences sp = MainApp.context.getSharedPreferences("config",
                Context.MODE_PRIVATE);
        sp.edit().putInt(key, value).commit();
    }

    public  int getInt(String key, int defValue) {
        SharedPreferences sp = MainApp.context.getSharedPreferences("config",
                Context.MODE_PRIVATE);
        return sp.getInt(key, defValue);
    }
    public  void putFloat(String key, float value) {
        SharedPreferences sp = MainApp.context.getSharedPreferences("config",
                Context.MODE_PRIVATE);
        sp.edit().putFloat(key, value).commit();
    }

    public  float getFloat(String key, float defValue) {
        SharedPreferences sp = MainApp.context.getSharedPreferences("config",
                Context.MODE_PRIVATE);
        return sp.getFloat(key, defValue);
    }
    public  void remove(String key) {
        SharedPreferences sp = MainApp.context.getSharedPreferences("config",
                Context.MODE_PRIVATE);
        sp.edit().remove(key).commit();
    }

    public  void saveStr_list(List<String> strList, String key) {
        if (strList == null) {
            putString(key, "");
            return;
        }
        putString(key, "");
        StringBuilder builder = new StringBuilder();
        for (int i = 0, size = strList.size(); i < size; i++) {
            if (i == size - 1) {
                builder.append(strList.get(i));
            } else {
                builder.append(strList.get(i)).append(";");
            }
        }
        putString(key, builder.toString());
    }

    public  ArrayList<String> getStr_list(String key) {
        ArrayList<String> list = new ArrayList<>();
        String string = getString(key, "");
        if (TextUtils.isEmpty(string))
            return list;
        String[] split = string.split(";");
        for (int i = 0; i < split.length; i++) {
            list.add(split[i]);
        }
        return list;

    }



}
