package com.ble.mylibrary.usb;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.text.TextUtils;
import android.util.Log;

import com.ble.mylibrary.LansManager;
import com.ble.mylibrary.core.DeviceOrders;
import com.ble.mylibrary.core.DeviceParameter;
import com.ble.mylibrary.interfaces.WeightUpdateCallback;
import com.ble.mylibrary.manager.VisBle;
import com.ble.mylibrary.outdevice.BleManager;
import com.ble.mylibrary.usb.entity.SerialEntity;
import com.ble.mylibrary.usb.entity.UsbEntity;
import com.ble.mylibrary.utils.LogUtils;
import com.ble.mylibrary.utils.LogsFileUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import cn.wch.uartlib.WCHUARTManager;
import cn.wch.uartlib.callback.IUsbStateChange;
import cn.wch.uartlib.chip.type.ChipType2;

public class UsbManager {
    private UsbManager() {
    }

    private static UsbManager instance;

    public static UsbManager getInstance() {
        if (instance == null) {
            instance = new UsbManager();
        }
        return instance;
    }

    private UsbEntity usbEntity;
    private boolean isUsbDevice = false;
    //usb供应商id
    private int usbVendorId = 6790;
    private int size_usb_devices = 0;

    public UsbEntity getWeightDeviceEntity() {
        return usbEntity;
    }

    public UsbEntity updateEntity(UsbDevice usbDevice, Context context) {
        //根据vid/pid获取芯片类型
        ChipType2 chipType = null;
        try {
            chipType = WCHUARTManager.getInstance().getChipType(usbDevice);
            //获取芯片串口数目,为负则代表出错
            int serialCount = WCHUARTManager.getInstance().getSerialCount(usbDevice);
            //构建recyclerView所绑定的数据,添加设备
            ArrayList<SerialEntity> serialEntities = new ArrayList<>();
            for (int i = 0; i < serialCount; i++) {
                SerialEntity serialEntity = new SerialEntity(usbDevice, i);
                serialEntities.add(serialEntity);
            }
            UsbEntity usbEntity = new UsbEntity(usbDevice, chipType.getDescription(), serialEntities);
            //如果不是电池,并且只有一个usb---认为是usb设备
            if (size_usb_devices == 1 && !isBattaryUsbDevice(usbDevice)) {
                this.usbEntity = usbEntity;
                VisBle.getInstance().close(false);
            }else if (isWeightUsbDevice(usbDevice)){//直接判断是否是usb秤
                this.usbEntity = usbEntity;
                //在此处断开蓝牙连接---如果蓝牙连接了---在此处断开蓝牙
                VisBle.getInstance().close(false);
            }
            return usbEntity;
            //修改连接方式为usb
        } catch (Exception e) {
            e.printStackTrace();
            LogsFileUtils.appenText_io("UsbEntity:更新实体类发生错误:" + e.toString());

        }
        return null;
    }

    /**
     * 获取已连接设备-----只获取秤的usb设备---不能获取电池的usb
     */
    public UsbDevice getConnectDevice() {
        ArrayList<UsbDevice> connectedDevices = WCHUARTManager.getInstance().getConnectedDevices();
        if (connectedDevices.isEmpty()) {
            return null;
        }
        if (size_usb_devices == 1) {
            return connectedDevices.get(0);
        } else {
            List<UsbDevice> list = connectedDevices.stream().filter(this::isWeightUsbDevice).collect(Collectors.toList());
            if (!list.isEmpty()) {
                return list.get(0);
            } else {
                return null;
            }
        }

    }

    public void initUsb(Context context) {

        //1.有蓝牙连接着---那么断开蓝牙---连接usb
        // TODO: 2023-07-27 有待考虑,是否要断开蓝牙
        if (LansManager.isBleConnect()) {
//            VisBle.getInstance().close(true);
            LogsFileUtils.appenText_io("蓝牙连接,禁止usb连接");
            return;
        }

        //判断usb是否可用--默认蓝牙连接
        boolean usbenable = context.getPackageManager().hasSystemFeature("android.hardware.usb.host");
        if (usbenable) { //usb可用--判断是否有usb设备
            try {

                ArrayList<UsbDevice> usbDeviceArrayList = WCHUARTManager.getInstance().enumDevice();
                if (!usbDeviceArrayList.isEmpty()) {
                    //获取是秤的usb设备
                    Log.i("usb-size", usbDeviceArrayList.size() + "");
                    size_usb_devices = usbDeviceArrayList.size();
//                    usbDeviceArrayList.forEach(device -> {
//                        Log.i("usb-device", device.toString());
//                    });


                    //只有一个usb,并且不是电池-----认为是usb设备
                    if (usbDeviceArrayList.size() == 1) { //有个漏洞，如果称重传感器损坏，但是充电好着，就会出问题---旧设备
                        UsbDevice device_usb = usbDeviceArrayList.get(0);
                        if (device_usb.getVendorId() == usbVendorId) {
                            if (!isBattaryUsbDevice(device_usb)) {
                                isUsbDevice = true;
                            }
                            //初始化---是都要初始化的--初始化电池
                            VisUsb.getInstance().init(context, device_usb);
                        }

                    } else {
                        usbDeviceArrayList.forEach(device -> {
                            String productName = device.getProductName(); //Scale_USBdata  //产品描述信息
                            Log.i("usb3", productName);
//                        String manufacturerName = device.getManufacturerName();//Lansdata //厂商描述信息
//                        String serialNumber = device.getSerialNumber();//UR55022001---序列号
                            if (isWeightUsbDevice(device)) {
                                isUsbDevice = true;
                            }
                            if (device.getVendorId() == usbVendorId) { //所有沁恒家的设备都会进行连接
                                VisUsb.getInstance().init(context, device);
                            }
                        });
                    }


                } else {
                    //没有测到可用的usb端口
                    DeviceOrders.device_data_status = DeviceOrders.flag_disconnect_nousb;
                    LogsFileUtils.appenText_io("未检测到usb设备");

                    isUsbDevice = false;
                    BleManager.init(context);
                }
                monitorUSBState();
            } catch (Exception e) {
//                e.printStackTrace();
                LogsFileUtils.appenText_io("过滤连接蓝牙发生错误:" + e.toString());

            }
        } else {
            isUsbDevice = false;
            LogsFileUtils.appenText_io("usb不可用");
        }
    }


    /**
     * 监测USB的状态
     */
    private void monitorUSBState() {
        WCHUARTManager.getInstance().setUsbStateListener(new IUsbStateChange() {
            @Override
            public void usbDeviceDetach(UsbDevice device) {
                //获取是否秤的usb设备移除了
                boolean b = isWeightUsbDevice(device);
                if (b) {
                    LogUtils.i("usb", "usb设备移除了::" + device.toString());
                    //判断移除的设备是不是刚才插入的设备----是不是称重设备
                    LogsFileUtils.appenText_io("检测到usb设备移除了");
                    VisUsb.getInstance().close(true);
                    DeviceOrders.device_data_status = DeviceOrders.flag_disconnect_activited;
//                    VisUsb.getInstance().cancelHeart();
                    notiyUsbColose();
                }

            }

            @Override
            public void usbDeviceAttach(UsbDevice device) {
                //设备插入
                //获取是否秤的usb设备插入了
//                boolean b = isWeightUsbDevice(device);
//                if (b) {
                LogUtils.i("usb", "usb设备插入了::" + device.toString());
                LogsFileUtils.appenText_io("检测到usb设备插入了");

                UsbManager.getInstance().initUsb(LansManager.getContext());
//                }

            }

            @Override
            public void usbDevicePermission(UsbDevice device, boolean result) {
                //请求打开设备权限结果
                //获取是否秤的usb设备权限同意了
//                boolean b = isWeightUsbDevice(device);
//                if (b) {
                LogUtils.i("usb", "usb权限打开了:" + result);
                LogsFileUtils.appenText_io("检测到usb权限打开了");
                UsbManager.getInstance().initUsb(LansManager.getContext());
//                }

            }
        });
    }

    /**
     * 判断是否是称重usb
     */
    private boolean isWeightUsbDevice(UsbDevice device) {
        if (device != null && !TextUtils.isEmpty(device.getProductName()) && device.getProductName().equals(DeviceParameter.usb_device_productName)) {
            return true;
        }
        return false;
    }

    private boolean isBattaryUsbDevice(UsbDevice device) {
        if (device != null && !TextUtils.isEmpty(device.getProductName()) && device.getProductName().equals(DeviceParameter.usb_device_battery_productName)) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 获取称重的usb设备
     */
    private UsbDevice getWeightUsbDevice(ArrayList<UsbDevice> list) {
        for (UsbDevice usbDevice : list) {
            if (usbDevice.getVendorId() == usbVendorId) {
                return usbDevice;
            }
        }
        return null;
    }

    private WeightUpdateCallback wucb;

    public void setWUCallback(WeightUpdateCallback wucb) {
        this.wucb = wucb;
    }

    public boolean getIsUsbDevice() {
        return isUsbDevice;
    }

    public void notiyUsbColose() {
        if (wucb != null) {
            DeviceOrders.device_data_isError = true;
            wucb.onWeightUpdate(null, false, false, false, null, DeviceOrders.device_data_status, true);
        }
    }
}
