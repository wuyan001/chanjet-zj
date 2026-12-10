package com.ble.mylibrary;

import android.app.Application;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.ble.mylibrary.common.DeviceConfig;
import com.ble.mylibrary.interfaces.ReceviCallback;
import com.ble.mylibrary.outdevice.BleManager;
import com.ble.mylibrary.outdevice.LScaleHelper;
import com.ble.mylibrary.request.ReceviRequestQueue;
import com.ble.mylibrary.serial.SerialManager;
import com.ble.mylibrary.usb.UsbManager;
import com.ble.mylibrary.usb.entity.UsbEntity;
import com.ble.mylibrary.utils.LogsFileUtils;

import cn.wch.uartlib.WCHUARTManager;
import cn.wch.uartlib.chip.type.ChipType2;

public class LansManager {
    private static LansManager instance;
    public static Application app;

    private LansManager() {
    }

    public static LansManager getInstance() {
        if (instance == null) {
            instance = new LansManager();
        }
        return instance;
    }

    private static DeviceConfig deviceConfig = DeviceConfig.getInstance();

//    private static  int connect_curr = -1;
//    public static  int connect_ble = 1;
//    public static  int connect_usb = 2;
//    public static  int connect_no = -1;
//
//    public static void  setConnectMethod(int method){
//        connect_curr = method;
//    }

    //可通过---连接设备来确定
    public static boolean isBleConnect() {
//        return  connect_curr == connect_ble;
        return BleManager.getConnectDevice() != null;
    }

    public static boolean isUsbConnect() {
        //    return  connect_curr == connect_usb;
        UsbEntity usbEntity = UsbManager.getInstance().getWeightDeviceEntity();
        if (usbEntity != null && usbEntity.getUsbDevice() != null) {
            return WCHUARTManager.getInstance().isConnected(usbEntity.getUsbDevice());
        }
        return false;
    }

    public static boolean isSerialConnect() {
        return SerialManager.getInstance().isConnect();
    }


//    public static  int getConnect_curr(){
//        return connect_curr;
//    }

    /**
     * 注册数据接受者
     */
    public static void registReceiveListenter(String key, ReceviCallback ReceviCallback) {
        ReceviRequestQueue.getInstance().set(key, ReceviCallback);
    }

    /**
     * 注销掉数据接受者
     */
    public static void unRegistReceiveListenter(String key) {
        ReceviRequestQueue.getInstance().removeRequest(key);
    }

    /**
     * 配置
     */
    public static DeviceConfig config() {
        return deviceConfig;
    }

    public LansManager init(Application application) {
        app = application;
        boolean b = SerialManager.getInstance().init();
//        if (!b) {
            WCHUARTManager.getInstance().init(application);
            //解决重复插拔导致的不识别问题
            WCHUARTManager.addNewHardwareAndChipType(0x1a86, 0x55D8, ChipType2.CHIP_CH9101H);
            WCHUARTManager.addNewHardwareAndChipType(0x1a86, 0x55D4, ChipType2.CHIP_CH9102F);
            //直接进行初始化吧
            UsbManager.getInstance().initUsb(application.getApplicationContext());
//        }


        //如果5s后,这两个还没有连接上,就认为是蓝牙秤
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!LScaleHelper.getInstance().isConnected()) { //谁都没有连接,那么就初始化ble
                LogsFileUtils.appenText_io("初始化蓝牙");
                Log.i("lsg", "初始化蓝牙");
                BleManager.init(application.getApplicationContext());
            }else{
                LogsFileUtils.appenText_io("串口秤或usb秤");
                Log.i("lsg", "串口秤或usb秤");

            }
        }, 5000);

       //清理日志---每次初始化都清理日志
        new Thread() {
            @Override
            public void run() {
                super.run();
                LogsFileUtils.clearLogsFile();
            }
        }.start();
        return this;
    }

    public LansManager setBleAutoConnect(boolean autoConnect) {
        LansManager.config().setBleAutoConnect(autoConnect);
        return this;
    }

    public LansManager setBleDisAutoConnect(boolean disAutoConnect) {
        LansManager.config().setDisAutoConnect(disAutoConnect);
        return this;
    }

    public static Context getContext() {
        return app.getApplicationContext();
    }

}
