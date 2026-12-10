package com.ble.mylibrary.outdevice;


import android.bluetooth.BluetoothDevice;

import com.ble.mylibrary.interfaces.BDCallback;
import com.ble.mylibrary.interfaces.BatteryStatusCallback;
import com.ble.mylibrary.interfaces.PowerLevel;
import com.ble.mylibrary.interfaces.SleepLevel;
import com.ble.mylibrary.interfaces.WeightMode;
import com.ble.mylibrary.interfaces.WeightUpdateCallback;

public interface ScaleHelperInterface {

    //计量
    int zero();//置零
    int tare();//去皮
    int setPeel(String data);//设置电子皮
    int clearTare();//清皮

    //设置
    int resetName(String blename); //重命名
    int setWeightMode(WeightMode weightMode);//设置模式
    int setPowerLevel(PowerLevel lever);//设置功率
    int setSleepLevel(SleepLevel lever);//设置休眠时间

   //查询
   int queryWeightMode();//查询当前模式
   void getBatteryStatus(BatteryStatusCallback callback); //不需要指令

   String requestVersion();

    //设备
    void setWUCallback(WeightUpdateCallback wucb);//称重回调
    void close();//关闭
    void startscan(boolean autoconnect, LScaleHelper.ScanCallback2 callback2);
    void getBDData(BDCallback callback);
    void sendData(String data);
    void stopscan();
    void connect(BluetoothDevice device, LScaleHelper.ConnectCallback2 callback2);


    boolean isConnected();

    BluetoothDevice getConnectDevice();
}
