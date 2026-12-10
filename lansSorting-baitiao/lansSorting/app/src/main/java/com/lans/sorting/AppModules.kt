package com.lans.sorting

import android.content.Context
import com.ble.mylibrary.outdevice.LScaleHelper
//import com.lsg.uvccamera.UVCCameraProxy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object AppModules {
    @Provides
    @Singleton
    fun getScaleHelper(@ApplicationContext ctx:Context):LScaleHelper{
        return  LScaleHelper.getInstance(ctx)
    }

//    @Provides
//    @Singleton
//    fun getUvcCameraProxy(@ApplicationContext ctx:Context): UVCCameraProxy {
//        return UVCCameraProxy(ctx)
//    }
}