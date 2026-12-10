package com.ble.mylibrary.usb;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.ble.mylibrary.core.DeviceOrders;
import com.ble.mylibrary.core.DeviceOrders_2202;
import com.ble.mylibrary.interfaces.ReceviCallback;
import com.ble.mylibrary.manager.VisBle;
import com.ble.mylibrary.request.ReceviRequestQueue;
import com.ble.mylibrary.usb.entity.SerialEntity;
import com.ble.mylibrary.usb.entity.UsbEntity;
import com.ble.mylibrary.utils.LogUtils;
import com.ble.mylibrary.utils.LogsFileUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Timer;

import cn.wch.uartlib.WCHUARTManager;
import cn.wch.uartlib.base.error.SerialErrorType;
import cn.wch.uartlib.callback.IDataCallback;
import cn.wch.uartlib.callback.IModemStatus;
import cn.wch.uartlib.exception.ChipException;
import cn.wch.uartlib.exception.NoPermissionException;
import cn.wch.uartlib.exception.UartLibException;

public class VisUsb {
    private static VisUsb instance;
    private Context context;

    private VisUsb() {
    }

    public static VisUsb getInstance() {
        if (instance == null) {
            instance = new VisUsb();
        }
        return instance;
    }

    ReceviRequestQueue mReceviRequestQueue = ReceviRequestQueue.getInstance();

    public void init(Context ctx, UsbDevice usbDevice) {
        this.context = ctx;
        open(usbDevice);
    }


    public void open(@NonNull UsbDevice usbDevice) {
        LogUtils.i("usb",usbDevice.toString());
        //2.有usb设备连接着---那么跳过
        if (WCHUARTManager.getInstance().isConnected(usbDevice)) {
            LogsFileUtils.appenText_io("当前设备连接着,停止连接逻辑");
            return;
        }

        try {
            boolean b = WCHUARTManager.getInstance().openDevice(usbDevice);
            if (b) {
                //打开成功
                LogUtils.i("usb", "设备打开成功");
                LogsFileUtils.appenText_io("打开usb设备成功");
                //关闭扫描
                VisBle.getInstance().stopScan(null);
                UsbEntity usbEntity = UsbManager.getInstance().updateEntity(usbDevice, context);
                if (usbEntity != null){
                    //应当关闭蓝牙?????
                    registerModemStatusCallback(usbDevice);
                    registerDataCallback(usbDevice);
                    //设置初始信息---波特率等
                    SerialEntity serialEntity = usbEntity.getSerialEntities().get(0);
                    WCHUARTManager.getInstance().setSerialParameter(usbDevice,serialEntity.getSerialNumber(),
                            9600,8,1,0,false);


                    //连接成功---获取初始信息
                    send(DeviceOrders_2202.Orders.order_request_initinfo);
                    //开始发送心跳
                    // sendHeart();
                }else{
                    LogUtils.i("usb", "设备打开失败");
                    LogsFileUtils.appenText_io("打开usb设备失败:usbEntity为null");
                }
            } else {
                //  Toast.makeText(context, "设备打开失败", Toast.LENGTH_LONG).show();
                LogUtils.i("usb", "设备打开失败");
                LogsFileUtils.appenText_io("打开usb设备失败");

            }
        } catch (ChipException e) {
            LogUtils.i("usb", "error:" + e.getMessage());
            LogsFileUtils.appenText_io("ChipException:"+e.toString());

        } catch (NoPermissionException e) {
            //没有权限打开该设备
            //申请权限
          //  Toast.makeText(context, "没有权限打开该设备", Toast.LENGTH_LONG).show();
            LogUtils.i("usb", "没有权限打开该设备");
            LogsFileUtils.appenText_io("没有权限打开该sub设备");
            requestPermission(usbDevice);
        } catch (UartLibException e) {
            e.printStackTrace();
            LogsFileUtils.appenText_io("UartLibException:"+e.toString());

        } catch (Exception e) {
            LogsFileUtils.appenText_io("设备打开错误:"+e.toString());

            throw new RuntimeException(e);
        }
    }

    private Timer timer_send;
    private Timer timer_check;



    //usb断开,移除---用心跳--自动取消
//    public  synchronized  void sendHeart() {
//        //1.先取消旧计时器
//
//
//        cancelHeart();
//
//        //2.发送心跳
//        if (timer_send == null){ //多次检测
//            timer_send = new Timer();
//        }
//
//        timer_send.schedule(new TimerTask() {
//            @Override
//            public void run() {
//              //  Log.i("eee", "heart");
//                send(DeviceOrders.orders_s_usb_heart);
//            }
//        }, 0, 1 * 1000); //1s发送一次
//
//        //3.心跳检测
//        if (timer_check == null){ //多次检测
//            timer_check = new Timer();
//        }
//        timer_check.schedule(new TimerTask() {
//            @Override
//            public void run() {
//               // Log.i("eee", "heart_检测");
//                if (DeviceOrders.device_usb_heart) {
//                    DeviceOrders.device_usb_heart = false; //收到对方的心跳了
//                } else { //没有收到对方心跳---说明数据线有问题
//                    Log.i("eee", "超时");
//                    DeviceOrders.device_data_status = DeviceOrders.flag_disconnect_nochannel;
//                    cancelHeart();
//                    //需要通知外部----usb连接断开了
//                    UsbManager.getInstance().notiyUsbColose();
//                }
//            }
//        }, 2*1000, 3*1000); //3s检测一次
//
//    }

//    public void cancelHeart() {
//        if (timer_send != null) {
//            Log.i("eee", "取消心跳");
//            timer_send.purge();
//            timer_send.cancel();
//            timer_send = null;
//        }
//        if (timer_check != null) {
//            timer_check.purge();
//            timer_check.cancel();
//            timer_check = null;
//        }
//    }

    public void send(String s) {
        if (TextUtils.isEmpty(s)) {
            LogUtils.i("usb", "发送内容为空");
            return;
        }
        UsbEntity usbEntity = UsbManager.getInstance().getWeightDeviceEntity();
        if (usbEntity == null){
            LogUtils.i("usb", "未找到usb称重设备");
            return;
        }
        byte[] bytes = null;
        bytes = s.getBytes(StandardCharsets.UTF_8);

//        SerialEntity serialEntity = UsbManager.getInstance().getDeviceEntity().getSerialEntities().get(0);
        SerialEntity serialEntity = usbEntity.getSerialEntities().get(0);
        int ret = writeData(serialEntity.getUsbDevice(), serialEntity.getSerialNumber(), bytes, bytes.length);
        if (ret > 0) {
          //  Log.i("eee", "发送成功");
        } else {

    //  Toast.makeText(context, "发送数据失败",Toast.LENGTH_LONG).show();
            LogUtils.i("usb", "发送数据失败");
        }
    }

    //写数据
    int writeData(UsbDevice usbDevice, int serialNumber, @NonNull byte[] data, int length) {
        try {
//            int write = WCHUARTManager.getInstance().writeData(usbDevice, serialNumber, data, length, 2000);
            int write = WCHUARTManager.getInstance().syncWriteData(usbDevice, serialNumber, data, length, 2000);
            return write;
        } catch (Exception e) {
          //  Toast.makeText(context, "发送数据失败:"+e.getMessage(),Toast.LENGTH_LONG).show();
            LogUtils.i("usb", "发送数据失败:" + e.getMessage());
        }
        return -2;
    }

    private void updateReadData(@NonNull UsbDevice usbDevice, int serialNumber, byte[] buffer, int length) {
        if (buffer == null) {
            return;
        }
        //接收到的数据---子线程
        //  String  result=new String(buffer,0,length);
//        Log.i("eee","收到数据:"+ new String(buffer,0,length));

//        Log.i("usbdata", new String(buffer));
        if (mReceviRequestQueue != null) {
            HashMap<String, ReceviCallback> map = mReceviRequestQueue.getMap();
            for (String key : map.keySet()) {
                final ReceviCallback receviCallback = map.get(key);
                receviCallback.onRecive(buffer);
            }
        }
    }

    private void registerDataCallback(UsbDevice usbDevice) {
        try {
            WCHUARTManager.getInstance().registerDataCallback(usbDevice, new IDataCallback() {
                @Override
                public void onData(int serialNumber, byte[] buffer, int length) {
                    //LogUtil.d(String.format(Locale.getDefault(),"serial %d receive data %d:%s", serialNumber,length, FormatUtil.bytesToHexString(buffer, length)));
                    //1.注意回调的执行线程与调用回调方法的线程属于同一线程
                    //2.此处所在的线程将是线程池中多个端点的读取线程，可打印线程id查看
                    //3.buffer是底层数组，如果此处将其传给其他线程使用，例如通过runOnUiThread显示数据在界面上,
                    //涉及到线程切换需要一定时间，buffer可能被读到的新数据覆盖，可以新建一个临时数组保存数据

                    if (buffer == null || buffer.length == 0) return;
                    byte[] data = new byte[length];
                    System.arraycopy(buffer, 0, data, 0, data.length);
                    updateReadData(usbDevice, serialNumber, data, length);
                }
            });
        } catch (Exception e) {
            LogUtils.i("usb", "registerdatacallback-error:" + e.getMessage());
            LogsFileUtils.appenText_io("registerdatacallback-error:"+e.toString());
        }
    }

    private void registerModemStatusCallback(UsbDevice usbDevice) {
        try {
            WCHUARTManager.getInstance().registerModemStatusCallback(usbDevice, new IModemStatus() {
                @Override
                public void onStatusChanged(int serialNumber, boolean isDCDRaised, boolean isDSRRaised, boolean isCTSRaised, boolean isRINGRaised) {
                    //子线程
                    LogUtils.i("usb", "usb状态改变");
                    LogsFileUtils.appenText_io("usb状态改变");
                }

                @Override
                public void onOverrunError(int serialNumber) {
                    try {
                        int count = WCHUARTManager.getInstance().querySerialErrorCount(usbDevice, serialNumber, SerialErrorType.OVERRUN);
                        //子线程
                        LogUtils.i("usb", "usb发生错误:" + count);
                        LogsFileUtils.appenText_io("usb发生错误:"+count);
                    } catch (Exception e) {
                        e.printStackTrace();
                        LogsFileUtils.appenText_io("onOverrunError发生错误:"+e.toString());

                    }
                }

                @Override
                public void onParityError(int serialNumber) {
                    try {
                        int count = WCHUARTManager.getInstance().querySerialErrorCount(usbDevice, serialNumber, SerialErrorType.PARITY);
                        //子线程
                        LogUtils.i("usb", "parity error:" + count);
                        LogsFileUtils.appenText_io("parity error::"+count);

                    } catch (Exception e) {
                        e.printStackTrace();
                        LogsFileUtils.appenText_io("onParityError发生错误:"+e.toString());

                    }
                }

                @Override
                public void onFrameError(int serialNumber) {
                    try {
                        int count = WCHUARTManager.getInstance().querySerialErrorCount(usbDevice, serialNumber, SerialErrorType.FRAME);
                        LogUtils.i("usb", "frame error:" + count);
                        LogsFileUtils.appenText_io("frame error:"+count);

                    } catch (Exception e) {
                        e.printStackTrace();
                        LogsFileUtils.appenText_io("onFrameError:"+e.toString());

                    }
                }

            });
        } catch (Exception e) {
            e.printStackTrace();
            LogsFileUtils.appenText_io("registerModemStatusCallback中发生错误:"+e.toString());

        }
    }


    /**
     * 申请读写权限
     *
     * @param usbDevice
     */
    private void requestPermission(@NonNull UsbDevice usbDevice) {
        try {
            WCHUARTManager.getInstance().requestPermission(context, usbDevice);
        } catch (Exception e) {
            LogUtils.i("usb","申请权限报错:" + e.getMessage());
        }
    }

    public void close(boolean notify) {
        UsbDevice usbDevice = UsbManager.getInstance().getConnectDevice();
     //   cancelHeart();

        DeviceOrders.device_data_status = DeviceOrders.flag_disconnect_activited;
        //需要通知外部----usb连接断开了
        UsbManager.getInstance().notiyUsbColose();
        if (usbDevice != null && WCHUARTManager.getInstance().isConnected(usbDevice)) {
            WCHUARTManager.getInstance().disconnect(usbDevice);
        }
    }


}
