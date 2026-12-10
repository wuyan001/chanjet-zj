package com.lans.sorting.utils

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.content.pm.PackageManager
import android.os.Build
import android.text.TextUtils
import androidx.core.app.ActivityCompat
import com.ble.mylibrary.outdevice.LScaleHelper
import com.lans.sorting.MainApp
import com.lans.sorting.config.KEY_CONNECTED_NAME
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class   BleAutoConnectUtils  @Inject constructor(private val lScaleHelper: LScaleHelper){
    private var  connectedCount = 0
    private val maxAutoConnectCount = 5
    //自动连接设备
    fun autoConnect() {
        connectedCount = 0
        val preConnectedBlueAddress = PrefUtils.getInstance().getString(KEY_CONNECTED_NAME, "")
        val connected = lScaleHelper.isConnected
        if (!connected) { //需增加--设备切换
            lScaleHelper.startscan(false) { device, rssi ->
                if (TextUtils.isEmpty(preConnectedBlueAddress)) {
                       val name = device.name?.lowercase()
                        name?.let {
                            if (it.contains("br") || it.contains("lans")
                                ||it.contains("ble") || it.contains("scale")) {
                                connectdevice(device)
                            }
                        }
                    connectdevice(device)
                } else if (preConnectedBlueAddress == device.name) {
                    connectdevice(device)
                }
            }
        }
    }
    //发起连接时,扫描就停止了---只连接了一次
    private fun connectdevice(device: BluetoothDevice) {
        lScaleHelper.connect(device) { result, connect_device ->
            connectedCount++
            when(result){
                1 -> { //连接成功
                    connectedCount = 0
                    PrefUtils.getInstance().putString(KEY_CONNECTED_NAME,connect_device.name)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val granted =   ActivityCompat.checkSelfPermission(MainApp.context, Manifest.permission.BLUETOOTH_CONNECT)
                        if (granted == PackageManager.PERMISSION_GRANTED){
                            T.showShort("设备:${connect_device.name} 连接成功")
                        }else{
                            T.showShort("设备连接成功")
                        }
                    }else{
                        T.showShort("设备:${connect_device.name} 连接成功")
                    }
                }
              2-> { //连接失败
                  validateConnect(device)
                  T.showShort("发起内置连接")
              }
              21-> {//有usb设备连接

              }
              3-> {//连接主动断开

              }
              31-> {//连接意外断开
                  validateConnect(device)
                  T.showShort("发起内置连接")

              }
            }
        }
    }
    private fun  validateConnect(device: BluetoothDevice){
        if (connectedCount <= maxAutoConnectCount){
            connectdevice(device)
        }else{
            connectedCount = 0
        }
    }
}