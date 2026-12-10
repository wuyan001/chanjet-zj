package com.ble.mylibrary.outdevice;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.util.Log;

import com.ble.mylibrary.LansManager;
import com.ble.mylibrary.core.DeviceOrders;
import com.ble.mylibrary.core.DeviceOrders_1;
import com.ble.mylibrary.core.DeviceOrders_2202;
import com.ble.mylibrary.core.DeviceParameter;
import com.ble.mylibrary.interfaces.BDCallback;
import com.ble.mylibrary.interfaces.BatteryStatusCallback;
import com.ble.mylibrary.interfaces.ClearPeelCallback;
import com.ble.mylibrary.interfaces.DeviceSetOrdersCallback;
import com.ble.mylibrary.interfaces.MaxPeelCallback;
import com.ble.mylibrary.interfaces.MaxWeightCallback;
import com.ble.mylibrary.interfaces.ModeCallback;
import com.ble.mylibrary.interfaces.PeelCallback;
import com.ble.mylibrary.interfaces.PowerCallback;
import com.ble.mylibrary.interfaces.PowerLevel;
import com.ble.mylibrary.interfaces.QModeCallback;
import com.ble.mylibrary.interfaces.ResetNameCallback;
import com.ble.mylibrary.interfaces.SensorTypeCallback;
import com.ble.mylibrary.interfaces.SleepCallback;
import com.ble.mylibrary.interfaces.SleepLevel;
import com.ble.mylibrary.interfaces.WeightMode;
import com.ble.mylibrary.interfaces.WeightUpdateCallback;
import com.ble.mylibrary.interfaces.ZeroCallback;
import com.ble.mylibrary.interfaces.ZeroRangeCallback;
import com.ble.mylibrary.interfaces.ZeroSpeedCallback;
import com.ble.mylibrary.interfaces.ZhipiCallback;
import com.ble.mylibrary.manager.VisBle;
import com.ble.mylibrary.outdevice.controller.presenter.SwitchPresenter;
import com.ble.mylibrary.serial.SerialManager;
import com.ble.mylibrary.usb.UsbManager;
import com.ble.mylibrary.usb.VisUsb;
import com.ble.mylibrary.utils.LogUtils;
import com.ble.mylibrary.utils.LogsFileUtils;

import java.util.ArrayList;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;

import cn.wch.uartlib.WCHUARTManager;

public class LScaleHelper implements ScaleHelperInterface {
    private static SwitchPresenter presenter;
    private static LScaleHelper helper;
    private BlockingDeque<Integer> que_int = new LinkedBlockingDeque<>();
    private BlockingDeque<Float> que_foat = new LinkedBlockingDeque<>();
    public static Context context;

    static {
        presenter = new SwitchPresenter();
    }

    public static synchronized LScaleHelper getInstance(Context contexts) {
        context = contexts;
        if (helper == null) {
            helper = new LScaleHelper(contexts);
        }
        return helper;

    }

    public static synchronized LScaleHelper getInstance() {
        if (context == null) {
            context = LansManager.getContext();
        }
        if (helper == null) {
            helper = new LScaleHelper(context);
        }
        return helper;
    }

    private LScaleHelper(Context context) {
//        UsbManager.getInstance().initUsb(context);
//        BleManager.init(context);
    }

    public void retryConnectUsb() {
        boolean isconnect = LScaleHelper.getInstance(context).isConnected();
        if (!isconnect) { //先连接串口,串口失败的话,再连接usb-----蓝牙不考虑
            boolean b = SerialManager.getInstance().init();
            if (!b){
                 UsbManager.getInstance().initUsb(context);
            }
        }
    }


    /**
     * -1:旧版本没有返回值
     * 0:未连接
     * 1:成功
     * 2:有皮重不允许置零
     * 3:置零超出范围
     * 0xff:超时
     */
    @Override
    public int zero() {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2202) {
            presenter.sendData(DeviceOrders_1.order_zero);
            return -1;
        }

        try {
            clearQue();
            //回调是在子线程中
            presenter.setZero(new ZeroCallback() {
                @Override
                public void ok(Object... params) {
                    que_int.offer(1);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);
                }
            });
            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * -1:旧版本没有返回值
     * 0:未连接
     * 1:成功
     * 2:零点错误报警
     * 3:超过去皮范围
     * 4:有数字皮,不可去得给对方称重皮
     * 0xff:超时
     */
    @Override
    public int tare() {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2202) {
            presenter.sendData(DeviceOrders_1.order_peel);
            return -1;
        }

        try {
            clearQue();
            presenter.setPeel(new PeelCallback() {
                @Override
                public void ok(Object... params) {
                    que_int.offer(1);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);

                }
            });

            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * -2:没有此功能
     * 0:未连接
     * 0xff:超时
     */
    public float queryZeroRange() {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2207) {
            return -2;
        }

        try {
            clearQue();
            presenter.queryZeroRange(new ZeroRangeCallback() {
                @Override
                public void ok(Object... params) {
                    float result = (Float) params[0];
                    que_foat.offer(result);
                }

                @Override
                public void err(int state) {
                    que_foat.offer((float) state);

                }
            });

            return que_foat.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * 查询传感器类型
     * -2:没有此功能
     * 0:未连接
     * 0xff:超时
     */
    public int querySensormodel() {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2207) {
            return -2;
        }

        try {
            clearQue();
            presenter.querySensormodel(new SensorTypeCallback() {
                @Override
                public void ok(Object... params) {
                    int result = (Integer) params[0];
                    que_int.offer(result);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);

                }
            });

            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * 设置传感器类型
     * -2:没有此功能
     * -1:设置成功
     * 0:未连接
     * 0xff:超时
     * -0xff:设置失败
     */
    public int setSensormodel(int type) {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2207) {
            return -2;
        }

        try {
            clearQue();
            presenter.setSensormodel(type, new DeviceSetOrdersCallback() {
                @Override
                public void ok(Object... params) {
                    que_int.offer(1);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);

                }
            });

            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * 设置最大去皮量
     * -2:没有此功能
     * 0:未连接
     * 0xff:超时
     * -0xff:设置失败
     */
    public int setMaxtare(float maxtare) {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2207) {
            return -2;
        }

        try {
            clearQue();
            presenter.setMaxtare(maxtare, new DeviceSetOrdersCallback() {
                @Override
                public void ok(Object... params) {
                    que_int.offer(1);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);

                }
            });

            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * 设置最大去皮量
     * -2:没有此功能
     * 0:未连接
     * 0xff:超时
     * -0xff:设置失败
     */
    public int setZeroRange(float maxtare) {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2207) {
            return -2;
        }

        try {
            clearQue();
            presenter.setZeroRange(maxtare, new DeviceSetOrdersCallback() {
                @Override
                public void ok(Object... params) {
                    que_int.offer(1);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);

                }
            });

            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * 设置零点速度
     * -2:没有此功能
     * 0:未连接
     * 0xff:超时
     * -0xff:设置失败
     */
    public int setZeroSpeed(int zerospeed) {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2207) {
            return -2;
        }

        try {
            clearQue();
            presenter.setZeroSpeed(zerospeed, new DeviceSetOrdersCallback() {
                @Override
                public void ok(Object... params) {
                    que_int.offer(1);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);

                }
            });

            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * -2:没有此功能
     * 0:未连接
     * 0xff:超时
     */
    public float queryMaxTar() {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2207) {
            return -2;
        }

        try {
            clearQue();
            presenter.queryMaxTare(new MaxPeelCallback() {
                @Override
                public void ok(Object... params) {
                    float result = (Float) params[0];
                    que_foat.offer(result);
                }

                @Override
                public void err(int state) {
                    que_foat.offer((float) state);

                }
            });

            return que_foat.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * 最大量程
     * -2:没有此功能
     * 0:未连接
     * 0xff:超时
     */
    public float queryMaxWeight() {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2207) {
            return -2;
        }

        try {
            clearQue();
            presenter.queryMaxWeight(new MaxWeightCallback() {
                @Override
                public void ok(Object... params) {
                    float result = (Float) params[0];
                    que_foat.offer(result);
                }

                @Override
                public void err(int state) {
                    que_foat.offer((float) state);

                }
            });

            return que_foat.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * 零点速度
     * -2:没有此功能
     * 0:未连接
     * 最终值:1/2/3
     * 0xff:超时
     */
    public int queryZeroSpeed() {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2207) {
            return -2;
        }

        try {
            clearQue();
            presenter.queryZeroSpeed(new ZeroSpeedCallback() {
                @Override
                public void ok(Object... params) {
                    Integer result = (Integer) params[0];
                    que_int.offer(result);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);

                }
            });

            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * 0:未连接
     * 1:成功
     * 2:有称重皮存在,添加数字皮失败
     * 3:重量不稳定
     * 4:零点错误
     * 5:去皮超范围
     * 6:输入的去皮值错误
     * 0xff:超时---新版本才有
     * 0xee:旧版本---成功没有返回---时间到了自动取消
     */
    @Override
    public int setPeel(String data) {
        if (!isConnected()) {
            return 0;
        }
        try {
            clearQue();
            //回调是在子线程中
            presenter.set_peel(data, new ZhipiCallback() {
                @Override
                public void ok(Object... params) {
                    que_int.offer(1);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);
                }
            });
            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * 0:没有连接
     * 1:成功
     * 0xff:超时---新版本才有
     */
    @Override
    public int clearTare() {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2202) {
            presenter.sendData(DeviceOrders_1.order_clear_peel);
            return 1;
        }
        try {
            clearQue();
            presenter.setClearPeel(new ClearPeelCallback() {
                @Override
                public void ok(Object... params) {
                    que_int.offer(1);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);

                }
            });

            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * -2:没有此项功能
     * 0:没连接
     * 1:重置成功
     * 2:位数不是8位
     * oxff:超时---新版本才有
     */
    @Override
    public int resetName(String blename) {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2202) {
            return -2;
        }

        if (!isConnected()) {
            return 0;
        }
        try {
            clearQue();
            //回调是在子线程中
            presenter.resetName(blename, new ResetNameCallback() {
                @Override
                public void ok(Object... params) {
                    que_int.offer(1);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);
                }
            });
            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * 0:没连接
     */
    public int queryDigits() {
        if (!isConnected()) {
            return 0;
        }
        return DeviceParameter.POINT_NUM;
    }

    /**
     * -2:没有此项功能
     * 0:没连接
     * 1:切换成功
     * 0xff:超时---新版本才有
     */
    @Override
    public int setWeightMode(final WeightMode weightMode) {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2202) {
            return -2;
        }

        try {
            clearQue();
            presenter.setWeightMode(weightMode, new ModeCallback() {
                @Override
                public void ok(Object... params) {
                    que_int.offer(1);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);

                }
            });

            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * -2:没有此项功能
     * 0:没连接
     * 1:切换成功
     * oxff:超时---新版本才有
     */
    @Override
    public int setPowerLevel(PowerLevel level) {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2202) {
            return -2;
        }

        try {
            clearQue();
            presenter.setPower(level, new PowerCallback() {
                @Override
                public void ok(Object... params) {
                    que_int.offer(1);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);

                }
            });

            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * -2:没有此项功能
     * 0:没连接
     * 1:切换成功
     * oxff:超时---新版本才有
     */
    @Override
    public int setSleepLevel(SleepLevel level) {
        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2202) {
            return -2;
        }

        try {
            clearQue();
            presenter.setSleep(level, new SleepCallback() {
                @Override
                public void ok(Object... params) {
                    que_int.offer(1);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);

                }
            });

            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * -2:没有此项功能
     * 0:没连接
     * 1:一般模式---不可切换
     * 2:一般模式---可以切换
     * 3:动物模式---不可切换
     * 4:动物模式---可以切换
     * oxff:超时---新版本才有
     */
    @Override
    public int queryWeightMode() {

        if (!isConnected()) {
            return 0;
        }
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2202) {
            return -2;
        }

        try {
            clearQue();
            presenter.getWeightMode(new QModeCallback() {

                @Override
                public void ok(Object... params) {
                    int mode = (Integer) params[0];
                    que_int.offer(mode);
                }

                @Override
                public void err(int state) {
                    que_int.offer(state);
                }
            });

            return que_int.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return -1;


    }


    /**
     * 不需要指令
     */
    @Override
    public void getBatteryStatus(BatteryStatusCallback callback) {
        presenter.getBatteryStatus(callback);
    }

    @Override
    public String requestVersion() {
        return DeviceParameter.ble_version;
    }


    @Override
    public void setWUCallback(WeightUpdateCallback wucb) {
        presenter.setWUCallback(wucb);
        UsbManager.getInstance().setWUCallback(wucb);
        SerialManager.getInstance().setWUCallback(wucb);
        if (wucb != null) {
            wucb.onWeightUpdate(null, false, false, false, null, DeviceOrders.device_data_status, true);
        }
        //主要是针对usb设备
        //usb连接成功--获取初始化信息
        //获取数据--获取初始化信息
        //蓝牙连接成功--获取初始化信息
        sendData(DeviceOrders_2202.Orders.order_request_initinfo); //请求获取初始化信息--版本号,小数点
    }

    @Override
    public void startscan(boolean autoconnect, ScanCallback2 callback2) {
        presenter.startScan(autoconnect, callback2);
    }


    @Override
    public void getBDData(BDCallback callback) {
        presenter.getBDData(callback);
    }

    @Override
    public void sendData(String data) {
        presenter.sendData(data);
    }

    @Override
    public void stopscan() {
        presenter.stopScan();
    }

    @Override
    public void connect(BluetoothDevice device, ConnectCallback2 callback2) {
        //先判断是否有usb设备连接着
        if (LansManager.isUsbConnect()) {
            LogUtils.i("usb", "有usb设备连接着");
            //将usb断开
            callback2.connectResult(DeviceOrders.flag_conflict_usb, null);
            return;
        }
        //先停止扫描
        stopscan();
        presenter.connect(device, callback2);
    }

    public void connect(String address, ConnectCallback2 callback2) {
        //先判断是否有usb设备连接着
        if (LansManager.isUsbConnect()) {
            LogUtils.i("usb", "有usb设备连接着");
            callback2.connectResult(DeviceOrders.flag_conflict_usb, null);
            return;
        }
        //先停止扫描
        stopscan();
        presenter.connect(address, callback2);
    }


    @Override
    public boolean isConnected() {
        boolean bleConnect = LansManager.isBleConnect();
        boolean usbConnect = LansManager.isUsbConnect();
        boolean serialConnect = LansManager.isSerialConnect();

        Log.i("lsg", "ble:"+bleConnect+";usb:"+usbConnect+";serial:"+serialConnect);
        LogsFileUtils.appenText_io("ble:"+bleConnect+";usb:"+usbConnect+";serial:"+serialConnect);
        return bleConnect || usbConnect || serialConnect;
    }

    //

    /**
     * 当前是usb还是蓝牙
     * 没有测到usb的话,认为是蓝牙---无论usb是打开成功还是失败
     */
    public boolean isUsbDevice() {
        return UsbManager.getInstance().getIsUsbDevice();
    }

    @Override
    public void close() {
        if (LansManager.isBleConnect()) {
            VisBle.getInstance().close(true);
        } else if (LansManager.isUsbConnect()) {
            VisUsb.getInstance().close(true);
        } else if (LansManager.isSerialConnect()) {
            SerialManager.getInstance().closeScalPort();
        }

    }

    @Override
    public BluetoothDevice getConnectDevice() {
        return BleManager.getConnectDevice();
    }

    private void clearQue() {
        if (que_int.poll() != null) {
            clearQue();
        }
    }


    public interface ScanCallback2 {
        void onScanning(BluetoothDevice device, final int rssi);
    }

    public interface ConnectCallback2 {
        void connectResult(int result, BluetoothDevice device);

    }

    public void setDebug(boolean debug) {
        LogUtils.setDebug(debug);
    }


    public UsbDevice getConnectUsbDevice() {
        UsbDevice usb = UsbManager.getInstance().getConnectDevice();
        return usb;
    }

    public ArrayList<UsbDevice> getConnectUsbDevices() {
        ArrayList<UsbDevice> list = WCHUARTManager.getInstance().getConnectedDevices();
        return list;
    }
}
