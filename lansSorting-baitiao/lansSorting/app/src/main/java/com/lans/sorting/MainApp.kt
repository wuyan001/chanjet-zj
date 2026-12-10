package com.lans.sorting

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.lans.sorting.config.KEY_BASEURL_TYPE
import com.lans.sorting.config.baseUrl_enterprise
import com.lans.sorting.config.baseUrl_self
import com.lans.sorting.config.baseUrl_test
import com.lans.sorting.config.current_base_url
import com.lans.sorting.utils.PrefUtils
import com.tencent.bugly.crashreport.CrashReport
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MainApp : Application() {

    companion object {
        @JvmField
        var mMainTreadId = 0

        @JvmField
        var handler: Handler? = null

        @JvmField
        var mainHandler: Handler? = null


        @SuppressLint("StaticFieldLeak")
        lateinit var context: Context
        var APP: Application? = null

    }

    override fun onCreate() {
        super.onCreate()
        context = baseContext
        APP = this
        mMainTreadId = android.os.Process.myTid()
        handler = Handler(Looper.myLooper()!!)
        mainHandler = Handler(Looper.getMainLooper())
        CrashReport.initCrashReport(applicationContext, "b83572ce7f", true)
        CrashReport.setDeviceModel(this, Build.MODEL)

//        LansManager.getInstance().setBleAutoConnect(true).setBleDisAutoConnect(true).init(this)

        //1:企业自建应用  2:应用商店应用
        val url_type = PrefUtils.getInstance().getInt(KEY_BASEURL_TYPE, 1)
        if (url_type == 1) {
            current_base_url = baseUrl_self
        } else if (url_type == 2) {
            current_base_url = baseUrl_enterprise
        } else if (url_type == 3) {
            current_base_url = baseUrl_test
        }
    }


}