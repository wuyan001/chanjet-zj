package com.ble.mylibrary.outdevice.controller.presenter;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.util.Log;

import com.ble.mylibrary.LansManager;
import com.ble.mylibrary.common.BleExceptionCode;
import com.ble.mylibrary.common.DeviceConfig;
import com.ble.mylibrary.core.DeviceOrders;
import com.ble.mylibrary.core.DeviceOrders_1;
import com.ble.mylibrary.core.DeviceParameter;
import com.ble.mylibrary.exception.BleException;
import com.ble.mylibrary.interfaces.BDCallback;
import com.ble.mylibrary.interfaces.BatteryStatusCallback;
import com.ble.mylibrary.interfaces.ClearPeelCallback;
import com.ble.mylibrary.interfaces.ConnectCallback;
import com.ble.mylibrary.interfaces.DeviceSetOrdersCallback;
import com.ble.mylibrary.interfaces.MaxPeelCallback;
import com.ble.mylibrary.interfaces.MaxWeightCallback;
import com.ble.mylibrary.interfaces.ModeCallback;
import com.ble.mylibrary.interfaces.PeelCallback;
import com.ble.mylibrary.interfaces.PeelMode;
import com.ble.mylibrary.interfaces.PowerCallback;
import com.ble.mylibrary.interfaces.PowerLevel;
import com.ble.mylibrary.interfaces.PrefUtils;
import com.ble.mylibrary.interfaces.QModeCallback;
import com.ble.mylibrary.interfaces.ReceviCallback;
import com.ble.mylibrary.interfaces.ResetNameCallback;
import com.ble.mylibrary.interfaces.ScanCallback;
import com.ble.mylibrary.interfaces.SensorTypeCallback;
import com.ble.mylibrary.interfaces.SleepCallback;
import com.ble.mylibrary.interfaces.SleepLevel;
import com.ble.mylibrary.interfaces.WeightMode;
import com.ble.mylibrary.interfaces.WeightUpdateCallback;
import com.ble.mylibrary.interfaces.ZeroCallback;
import com.ble.mylibrary.interfaces.ZeroRangeCallback;
import com.ble.mylibrary.interfaces.ZeroSpeedCallback;
import com.ble.mylibrary.interfaces.ZhipiCallback;
import com.ble.mylibrary.outdevice.BleManager;
import com.ble.mylibrary.outdevice.LScaleHelper;
import com.ble.mylibrary.outdevice.controller.DeviceProvider;
import com.ble.mylibrary.outdevice.controller.DeviceSender;
import com.ble.mylibrary.utils.DataWatchUtils;
import com.ble.mylibrary.utils.LogUtils;
import com.ble.mylibrary.utils.UiUtils;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * author: lsg
 * date: On 2020/2/4
 */
public class SwitchPresenter {
    private final DeviceProvider mProvider;
    private final DeviceSender mSender;
    private static WeightUpdateCallback dataCallBack;
    private boolean isFixed;
    public String weight;
    private BigDecimal weight_b;
    public float peel_data;
    public boolean isStable;
    public boolean isPeelLight;
    //int retryconnectcount = 0;
    private static LScaleHelper.ScanCallback2 scancallback2;
    private static LScaleHelper.ConnectCallback2 connectCallback2;
    private BDCallback bdcallback;
    private Pattern p_dot = Pattern.compile("M(\\d)Dot");
    Pattern p_v = Pattern.compile("V(\\d.\\d{3})");


    /**
     * 1.获取称重数据+设备状态+稳定信号+零点/去皮指示灯
     */

    private ReceviCallback receiveCallback = new ReceviCallback() {
        @Override
        public void onRecive(byte[] value) {
            //  if (!isFixed) { //正常数据
            String pre_data = new String(value);
//            Log.i("lsg55", pre_data);

            //usb的心跳---只要有数据,就认为有心跳
//            DeviceOrders.device_usb_heart = true;


            //usb线断开后,对方发送心跳,收到心跳----呼起自己的心跳
//            if (pre_data.contains(DeviceOrders.orders_s_usb_rheart)){
//                VisUsb.getInstance().sendHeart();
//                DeviceOrders.device_data_isError = true;
//                Log.i("eee", "收到对方错误心跳");
//                DeviceOrders.device_data_status = DeviceOrders.flag_disconnect_nochannel;
//                UsbManager.getInstance().notiyUsbColose();
//            }

            Matcher m_dot = p_dot.matcher(pre_data);
            Matcher m_v = p_v.matcher(pre_data);

            if (m_v.find()) {
//                int index_d = pre_data.indexOf("V");
//                String version = pre_data.substring(index_d, index_d + 6);
//                DeviceParameter.ble_version = pre_data;
//                String version_s = version.substring(1);
//                String version_ =   version_s.replaceAll("\\.","");
//                DeviceParameter.ble_version_curr_int = Integer.parseInt(version_);
                String v_version = m_v.group(1);
                DeviceParameter.ble_version = v_version;
                String version_ = v_version.replaceAll("\\.", "");
                DeviceParameter.ble_version_curr_int = Integer.parseInt(version_);

            } else if (m_dot.find()) {

                String dot = m_dot.group(1);
//                int index_d = pre_data.lastIndexOf("D");
//                char dot = pre_data.charAt(index_d - 1);
//                DeviceParameter.POINT_NUM = Integer.parseInt(dot+"");

                DeviceParameter.POINT_NUM = Integer.parseInt(dot);
            }
            String data = DataWatchUtils.getStringFromByte(value);
//            LogUtils.i("bledata","data:::"+data);


            isStable = DataWatchUtils.isStable(data); //是否稳定
            final boolean isZeroLight = DataWatchUtils.isZeroLight(data); //零点指示灯
            isPeelLight = DataWatchUtils.isPeelLight(data); //去皮指示灯
            final PeelMode peelMode = DataWatchUtils.getPeel(data);//获取皮重类型和皮重值


            peel_data = null == peelMode ? 0f : peelMode.getData();
            // Log.i("abc","peel_data:::"+peel_data);

            if (dataCallBack != null) { //获取称重数据
                weight = DataWatchUtils.getWeight(data, DeviceParameter.POINT_NUM);
                //   Log.i("abc","weight::"+weight);
                weight_b = new BigDecimal(weight);
                DataWatchUtils.setStatus(data);//获取设备状态
                UiUtils.runOnThread(new Runnable() {
                    @Override
                    public void run() {
                        if (dataCallBack != null){
                            dataCallBack.onWeightUpdate(weight_b, isStable, isPeelLight, isZeroLight, peelMode, DeviceOrders.device_data_status, DeviceOrders.device_data_isError);
                        }

                    }
                });

            }
            if (bdcallback != null) {
                UiUtils.runOnMainThread(() -> bdcallback.call(pre_data));
            }

        }

        @Override
        public void onRssi(int rssis) {
            if (dataCallBack != null) {
                dataCallBack.onrssi(rssis);
            }
        }
    };

    static ConnectCallback mIConnectCallback = new ConnectCallback() {
        @Override
        public void onSuccess(BluetoothDevice bluetoothDevice) {
            address = bluetoothDevice.getAddress();
            BleManager.stopScan(mScanCallback);
            PrefUtils.putAddress(context,address);
            if (connectCallback2 != null) {
                connectCallback2.connectResult(DeviceOrders.flag_connect_succ, bluetoothDevice);
            }
        }

        @Override
        public void onFaild(BleException e) {
            if (connectCallback2 != null) {
                LogUtils.i("ble", "e::" + e.toString());
                if (e.getCode() == BleExceptionCode.BLUTETOOTHADAPTER_ERR) {
                    connectCallback2.connectResult(DeviceOrders.flag_connect_bluetooth_faild, null);
                } else {
                    connectCallback2.connectResult(DeviceOrders.flag_connect_faild, null); //不重连,那么至少需要回调一次
                }
            }
             retryConnect();

        }

        @Override
        public void onDisconnect(boolean isActivitDissconnect) {
            if (isActivitDissconnect) {
                DeviceOrders.device_data_status = DeviceOrders.flag_disconnect_activited;
            } else {
                DeviceOrders.device_data_status = DeviceOrders.flag_disconnect_accident;
            }
            if (connectCallback2 != null) {
                connectCallback2.connectResult(DeviceOrders.device_data_status, null);
            }
            setDataCallDisconnect();
               retryConnect();
        }
    };

    private static void retryConnect() {
        //Log.i("abc", "连接断开,重连");
        if (LansManager.config().isDisAutoConnect()){
            LScaleHelper.getInstance(context).startscan(true, null);
        }
    }

    private static void setDataCallDisconnect() {
        DeviceOrders.device_data_isError = true;
        if (dataCallBack != null) {
            dataCallBack.onWeightUpdate(null, false, false, false, null, DeviceOrders.device_data_status, true);
        }
    }

    //搜索回调
    static ScanCallback mScanCallback = new ScanCallback() {
        @Override
        public void onScanTimeEnd() {
            //            mRefreshLayout.setRefreshing(false);
            //            if (bluetoothDevices.size() > 0) {
            //                Toast.makeText(MyApplication.context, "搜索结束", Toast.LENGTH_SHORT).show();
            //                // TODO: 2018/3/1 搜索完成
            //            } else {
            //                Toast.makeText(getContext(), "未搜索到Ble设备", Toast.LENGTH_SHORT).show();
            //            }
            //  mLeDeviceListAdapter.notifyDataSetChanged();
            // Log.i("abc", "扫描时间结束");

        }

        @Override
        public void onScanning(BluetoothDevice bluetoothDevice, int rssi, byte[] bytes) {
            /*自动连接*/
            //   Log.i("abc", "扫描到设备::" + bluetoothDevice.getName());
            boolean autoConnect = DeviceConfig.getInstance().isAutoConnect();
            if (autoConnect) {
                if (address.isEmpty()) {
                    String deviceName = bluetoothDevice.getName().toUpperCase();
                    if (deviceName.startsWith(DeviceOrders.bleName) || deviceName.startsWith(DeviceOrders.bleName2) ||
                            deviceName.startsWith(DeviceOrders.bleName3) || deviceName.startsWith(DeviceOrders.bleName4)) {
                        DeviceOrders.bleAddress = bluetoothDevice.getAddress();
                        //   Log.i("abc", "自动连接:" + bluetoothDevice.getAddress());
                        BleManager.connect(bluetoothDevice.getAddress(), mIConnectCallback);
                    }
                } else {
                    String curr_address = bluetoothDevice.getAddress();
                    if (address.equals(curr_address)) {
                        BleManager.connect(bluetoothDevice.getAddress(), mIConnectCallback);
                    }
                }
            }
            if (scancallback2 != null) {
                scancallback2.onScanning(bluetoothDevice, rssi);

            }

        }

        @Override
        public void err(int code) {
            Log.i("lsg", "扫描错误:" + code);

        }
    };

    public SwitchPresenter() {
        LansManager.registReceiveListenter("utils", receiveCallback);
        mProvider = new DeviceProvider(new ProviderPresenter());
        mSender = new DeviceSender(new SenderPresenter());


    }
    /**
     * 检测开关
     */

    /**
     * 1.1.获取称重数据+设备状态+稳定信号+零点/去皮指示灯+去皮值
     */
    public void setWUCallback(WeightUpdateCallback dataCallBack) {
        this.dataCallBack = dataCallBack;
    }

    /**
     * 2.获取电池状态(是否充电)+电压值+百分数电压值
     */
    public void getBatteryStatus(BatteryStatusCallback callback) {
        mProvider.getBatteryStatus(callback);
    }

    /**
     * 3.设置置皮量
     */
    public void set_peel(String zhipi_data, ZhipiCallback callback) {
        mSender.set_zpData(zhipi_data, callback);
    }


    /**
     * 5.切换页面请求称发送数据
     */
    public void wakeUpWeight() {
        BleManager.send(DeviceOrders_1.order_wakeup.getBytes(), null);
    }

    /**
     * 6.切换称重模式(动物,一般)
     */
    public void setWeightMode(final WeightMode weightMode, final ModeCallback callback) {
        mSender.setWeightMode(weightMode, callback);
    }

    /**
     * 7.获取当前称重模式
     */
    public void getWeightMode(QModeCallback callback) {
        mProvider.getWeightMode(callback);
    }

    /**
     * 8.置零
     */
    public void setZero(ZeroCallback callback) {
        mSender.setZero(callback);
    }

    public void resetName(String bleName, ResetNameCallback callback) {
        mSender.resetName(bleName, callback);
    }

    public void sendData(String data) {
        mSender.sendData(data);
    }

    /**
     * 9.去皮
     */
    public void setPeel(PeelCallback callback) {
        mSender.setPeel(callback);
    }

    /**
     * 10.查询最大去皮量
     */
    public void queryMaxTare(MaxPeelCallback callback) {
        mSender.queryMaxTare(callback);
    }

    /**
     * 11.可置零的零点范围
     */
    public void queryZeroRange(ZeroRangeCallback callback) {
        mSender.queryZeroRange(callback);
    }

    /**
     * 12.传感器类型
     */
    public void querySensormodel(SensorTypeCallback callback) {
        mSender.querySensormodel(callback);
    }

    /**
     * 13.设置传感器器类型
     */
    public void setSensormodel(int type, DeviceSetOrdersCallback callback) {
        mSender.setSensormodel(type, callback);
    }

    /**
     * 14.设置最大去皮量
     */
    public void setMaxtare(float maxtare, DeviceSetOrdersCallback callback) {
        mSender.setMaxtare(maxtare, callback);
    }

    /**
     * 15.设置零点范围
     */
    public void setZeroRange(float maxtare, DeviceSetOrdersCallback callback) {
        mSender.setZeroRange(maxtare, callback);
    }

    /**
     * 15.设置零点速度
     */
    public void setZeroSpeed(int maxtare, DeviceSetOrdersCallback callback) {
        mSender.setZeroSpeed(maxtare, callback);
    }

    /**
     * 11.查询最大量程
     */
    public void queryMaxWeight(MaxWeightCallback callback) {
        mSender.queryMaxWeight(callback);
    }

    /**
     * 12.零点跟踪速度
     */
    public void queryZeroSpeed(ZeroSpeedCallback callback) {
        mSender.queryZeroSpeed(callback);
    }

    /**
     * 10.清除皮重
     */
    public void setClearPeel(ClearPeelCallback callback) {
        mSender.setClearPeel(callback);
    }

    /**
     * 开始扫描并自动连接
     */
    public void startScan(boolean autoconnect, LScaleHelper.ScanCallback2 callback2) {
        DeviceConfig.getInstance().setBleAutoConnect(autoconnect);
        scancallback2 = callback2;
        BleManager.startScan(mScanCallback);
    }

    public void connect(BluetoothDevice device, LScaleHelper.ConnectCallback2 callback2) {
        connectCallback2 = callback2;
        DeviceOrders.bleAddress = device.getAddress();
        BleManager.connect(device, mIConnectCallback);
    }

    public void connect(String address, LScaleHelper.ConnectCallback2 callback2) {
        connectCallback2 = callback2;
        DeviceOrders.bleAddress = address;
        BleManager.connect(address, mIConnectCallback);
    }

    public void stopScan() {
        BleManager.stopScan(mScanCallback);
    }

    /**
     * 10.是否开始标定
     */
    public void startRangeFixed(boolean isFixed) {
        this.isFixed = isFixed;
    }

    public void getBDData(BDCallback callback) {
        this.bdcallback = callback;
    }

    public void setPower(PowerLevel level, PowerCallback callback) {
        mSender.setPower(level, callback);
    }

    public void setSleep(SleepLevel level, SleepCallback callback) {
        mSender.setSleep(level, callback);

    }

    private static String address = "";
    private static Context context;

    public static void requestAddress(Context context2) {
        context = context2;
        address = PrefUtils.getAddress(context2);
    }
}
