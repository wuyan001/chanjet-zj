package com.ble.mylibrary.interfaces;

import android.bluetooth.BluetoothDevice;
import android.content.Context;

public  class IManager {
       static void init(Context context){};

    /**
     * 开始扫描
     */
    static void startScan(ScanCallback callback){};



    /**
     * 停止扫描---回调与扫描的回调一样即可
     */
    static void stopScan(ScanCallback scanCallbackImpl){};

    /**
     * 连接
     */
    static   void connect(BluetoothDevice device, ConnectCallback IConnectCallback){};

    /**
     * 连接
     */
    static  void connect(String address, ConnectCallback IConnectCallback){};

    /**
     * 断开连接--因为是一对一连接,所以直接使用close就可以
     */
    static    void close(boolean notify){};

    /**
     * 判断设备是否连接着
     */
    static   boolean isConnected(String address){return  false;};

    /**
     * 获取已连接设备
     */
    static  BluetoothDevice getConnectDevice(){return  null;};

    /**
     * 判断设备是否连接着
     */
    static  boolean isConnected(BluetoothDevice device){return  false;};

    /**
     * 发送数据
     */
    static  void send(byte[] value, WriteCallback WriteCallback){};
}
