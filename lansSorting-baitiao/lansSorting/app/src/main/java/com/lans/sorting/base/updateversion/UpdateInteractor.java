package com.lans.sorting.base.updateversion;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import com.lans.sorting.MainApp;


/**
 * author: lsg
 * date: On 2019/12/19
 */
public class UpdateInteractor {

    /**
     * 获取版本号
     * @return
     */
    public static  int getVersionCode() {
        PackageManager pm = MainApp.context.getPackageManager();// 包管理器
        try {
            PackageInfo packageInfo = pm.getPackageInfo(MainApp.context.getPackageName(), 0);// 根据包名,获取相关信息
            int versionCode = packageInfo.versionCode;// 版本号
            return versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            // 包名未找到异常
            e.printStackTrace();
        }

        return -1;
    }

    public static String getVersionName(){
        try {
            PackageInfo pInfo = MainApp.context.getPackageManager().getPackageInfo(MainApp.context.getPackageName(), 0);
            return  pInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
         return "";
    }
}
