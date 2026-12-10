package com.ble.mylibrary.outdevice.controller;

import com.ble.mylibrary.LansManager;
import com.ble.mylibrary.core.DeviceOrders_2202;
import com.ble.mylibrary.core.DeviceParameter;
import com.ble.mylibrary.interfaces.BatteryStatusCallback;
import com.ble.mylibrary.interfaces.QModeCallback;
import com.ble.mylibrary.interfaces.ReceviCallback;
import com.ble.mylibrary.outdevice.BleManager;
import com.ble.mylibrary.outdevice.controller.presenter.ProviderPresenter;
import com.ble.mylibrary.utils.DataWatchUtils;
import com.ble.mylibrary.utils.UiUtils;

/**
 * author: lsg
 * date: On 2020/2/5
 */
public class DeviceProvider {
    private double pre_voltage = -1;
    private boolean pre_ischarge = false;

    private ReceviCallback receiveCallback = new ReceviCallback() {
        @Override
        public void onRecive(byte[] value) {
            String data = DataWatchUtils.getStringFromByte(value);
            DataWatchUtils.getVoltage_d_d(data);
            if (batteryStatusCallback != null) { //获取电池状态(是否充电)+电压值+百分数电压值
                if (pre_voltage != DeviceParameter.voltage || pre_ischarge != DeviceParameter.isCharge) {
                    pre_voltage = DeviceParameter.voltage;
                    pre_ischarge = DeviceParameter.isCharge;
                    UiUtils.runOnMainThread(new Runnable() {
                        @Override
                        public void run() {
                            batteryStatusCallback.callback(DeviceParameter.isCharge, DeviceParameter.voltage, DeviceParameter.voltage_percent);

                        }
                    });
                }
            }

            if (qModeCallback != null){//查询当前称重模式
                presenter.checkWeightModeResult(data,qModeCallback);
            }
        }

        @Override
        public void onRssi(int rssis) {
        }
    };
    ProviderPresenter presenter;
    public DeviceProvider(ProviderPresenter providerPresenter) {
        this.presenter = providerPresenter;
        LansManager.registReceiveListenter("provider", receiveCallback);
    }

    /**
     * 回调接口
     */
    private BatteryStatusCallback batteryStatusCallback;
    private QModeCallback qModeCallback;
    /**
     * 2.获取电池状态(是否充电)+电压值+百分数电压值
     */
    public void getBatteryStatus(BatteryStatusCallback callback) {
        this.batteryStatusCallback = callback;
    }

    /**
     * 7.获取当前称重模式
     */
    public void getWeightMode(QModeCallback callback) {
        this.qModeCallback = callback;
        BleManager.send(DeviceOrders_2202.Orders.order_query_mode.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                qModeCallback = null;
            }
        });
    }
}
