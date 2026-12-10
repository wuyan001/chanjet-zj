package com.ble.mylibrary.outdevice;

import android.bluetooth.BluetoothDevice;
import android.content.Context;

import com.ble.mylibrary.LansManager;
import com.ble.mylibrary.common.DeviceConfig;
import com.ble.mylibrary.interfaces.ConnectCallback;
import com.ble.mylibrary.interfaces.IManager;
import com.ble.mylibrary.interfaces.ScanCallback;
import com.ble.mylibrary.interfaces.WriteCallback;
import com.ble.mylibrary.manager.VisBle;
import com.ble.mylibrary.outdevice.controller.presenter.SwitchPresenter;
import com.ble.mylibrary.outdevice.system.LSSystemHelper;
import com.ble.mylibrary.serial.SerialManager;
import com.ble.mylibrary.usb.VisUsb;

/**
 * Created by lsg on 2018/2/27.
 * Ble设备管理
 */

public class BleManager extends IManager {
    public static void init(Context context) {
        VisBle.getInstance().init(context.getApplicationContext());
        DeviceConfig deviceConfig = LansManager.config()
                .setScanTimeout(Long.MAX_VALUE)
                .setConnectTimeout(2 * 1000)
                .setResponseTimeout(900)
                .setMaxConnectCount(1);
        LSSystemHelper.setContext(context);


        SwitchPresenter.requestAddress(context);
        //进行搜索--自动连接
        if (deviceConfig.isAutoConnect()){
            LScaleHelper.getInstance(context).startscan(true, null);
        }
    }

    /**
     * 开始扫描
     */
    public static void startScan(ScanCallback callback) {
        VisBle.getInstance().startScan(callback);
    }



    /**
     * 停止扫描---回调与扫描的回调一样即可
     */
    public static void stopScan(ScanCallback scanCallbackImpl) {
        VisBle.getInstance().stopScan(scanCallbackImpl);
    }

    /**
     * 连接
     */
    public static void connect(BluetoothDevice device, ConnectCallback IConnectCallback) {
        VisBle.getInstance().connect(device, IConnectCallback);

    }

    /**
     * 连接
     */
    public static void connect(String address, ConnectCallback IConnectCallback) {
        VisBle.getInstance().connect(address, IConnectCallback);
    }

    /**
     * 断开连接--因为是一对一连接,所以直接使用close就可以
     */
    public static void close(boolean notify) {
        VisBle.getInstance().close(notify);
    }

    /**
     * 判断设备是否连接着
     */
    public static boolean isConnected(String address) {
        return VisBle.getInstance().isConnected(address);
    }

    /**
     * 获取已连接设备
     */
    public static BluetoothDevice getConnectDevice() {
        return VisBle.getInstance().getConnectDevice();
    }
    /**
     * 发送数据
     */
    public static void send(byte[] value, WriteCallback WriteCallback) {
        //在此处判断是否拿到邦本号,没有拿到那就申请版本号
        if (LansManager.isBleConnect()){ //ble蓝牙
            VisBle.getInstance().send(value, WriteCallback);
        }else if (LansManager.isUsbConnect()){//usb
            VisUsb.getInstance().send(new String(value));
        }else  if (LansManager.isSerialConnect()){//串口
            SerialManager.getInstance().sendScalData(new String(value));
        }
    }
}







































