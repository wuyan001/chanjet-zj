package com.ble.mylibrary.serial;

import android.util.Log;

import com.ble.mylibrary.core.DeviceOrders;
import com.ble.mylibrary.core.DeviceOrders_2202;
import com.ble.mylibrary.core.DeviceParameter;
import com.ble.mylibrary.interfaces.ReceviCallback;
import com.ble.mylibrary.interfaces.WeightUpdateCallback;
import com.ble.mylibrary.request.ReceviRequestQueue;
import com.ble.mylibrary.utils.LogsFileUtils;

import java.io.IOException;
import java.security.InvalidParameterException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

import android_serialport_api.SerialPortFinder;

public class SerialManager {
    private static SerialManager instance;
    public SerialManager() {
    }
    public static SerialManager getInstance() {
        if (instance == null) {
            instance = new SerialManager();
        }
        return instance;
    }
    private  SerialControl com_scal = null;
    private   DispQueueThread dispQueue;//刷新显示线程
    private  SerialPortFinder mSerialPortFinder;//串口设备搜索
    private  ReceviRequestQueue mReceviRequestQueue = ReceviRequestQueue.getInstance();


    public  boolean init() {
        com_scal = new SerialControl();
        mSerialPortFinder = new SerialPortFinder();
        dispQueue = new DispQueueThread();
        dispQueue.start();
       boolean b =  openScalePort();
       return b;
    }
    //----------------------------------------------------打开串口
    private  boolean openScalePort() {
        com_scal.setPort("/dev/ttyS5");
        com_scal.setBaudRate("9600");
        try {
            com_scal.open();
            Log.i("serial", "打开串口成功!");
            LogsFileUtils.appenText_io("打开串口成功");
            sendScalData(DeviceOrders_2202.Orders.order_request_initinfo);
            //过个100ms查看是否获取到版本号了
            new Thread() {
                @Override
                public void run() {
                    super.run();
                    try {
                        sleep(100);
                       if (DeviceParameter.ble_version_curr_int == 0){
                           Log.i("lsg", "打开串口成功,但是没有返回版本号,主动断开串口");
                           LogsFileUtils.appenText_io("打开串口成功,但是没有返回版本号,主动断开串口");
                           closeScalPort();
                       }
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }

                }
            }.start();


            return  true;
        } catch (SecurityException e) {
            Log.i("serial", "打开串口失败:没有串口读/写权限!");
            LogsFileUtils.appenText_io("打开串口失败:没有串口读/写权限!");

        } catch (IOException e) {
            Log.i("serial", "打开串口失败:未知错误!");
            LogsFileUtils.appenText_io("打开串口失败:未知错误!");

        } catch (InvalidParameterException e) {
            LogsFileUtils.appenText_io("打开串口失败:参数错误!");
            Log.i("serial", "打开串口失败:参数错误!");
        }
        return false;
    }
    //----------------------------------------------------串口发送
    public void sendScalData(String order){
        if (com_scal != null && com_scal.isOpen()){
            com_scal.send(order.getBytes());
        }
    }
    //----------------------------------------------------关闭串口
    public void closeScalPort(){
        if (com_scal != null && com_scal.isOpen()){
            com_scal.stopSend();
            com_scal.close();
            DeviceOrders.device_data_status = DeviceOrders.flag_disconnect_activited;
            //需要通知外部----usb连接断开了
            notiyUsbColose();
        }
    }

    //----------------------------------------------------刷新显示线程
    private  class DispQueueThread extends Thread {
        private Queue<ComBean> queueList = new LinkedList<ComBean>();

        @Override
        public void run() {
            super.run();
            while (!isInterrupted()) {
                final ComBean ComData;
                while ((ComData = queueList.poll()) != null) {
                    String msg = new String(ComData.bRec);
                    Log.i("abc", "串口收到数据：："+msg);
                    if (mReceviRequestQueue != null) {
                        HashMap<String, ReceviCallback> map = mReceviRequestQueue.getMap();
                        for (String key : map.keySet()) {
                            final ReceviCallback receviCallback = map.get(key);
                            receviCallback.onRecive(ComData.bRec);
                        }
                    }
                    try {
                        Thread.sleep(100);//显示性能高的话，可以把此数值调小。
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    break;
                }
            }
        }

        public synchronized void AddQueue(ComBean ComData) {
            queueList.add(ComData);
        }
    }

    public class SerialControl  extends  SerialHelper{
        @Override
        protected void onDataReceived(ComBean ComRecData) {
            dispQueue.AddQueue(ComRecData);
        }
    }

    public  boolean isConnect(){
        return com_scal != null && com_scal.isOpen();
    }
    private WeightUpdateCallback wucb;
    public void setWUCallback(WeightUpdateCallback wucb) {
        this.wucb = wucb;
    }
    public void notiyUsbColose() {
        if (wucb != null) {
            DeviceOrders.device_data_isError = true;
            wucb.onWeightUpdate(null, false, false, false, null, DeviceOrders.device_data_status, true);
        }
    }
}
