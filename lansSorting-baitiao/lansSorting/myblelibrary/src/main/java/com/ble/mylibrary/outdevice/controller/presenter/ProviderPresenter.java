package com.ble.mylibrary.outdevice.controller.presenter;

import com.ble.mylibrary.core.DeviceOrders_2202;
import com.ble.mylibrary.interfaces.QModeCallback;

/**
 * author: lsg
 * date: On 2020/2/6
 */
public class ProviderPresenter extends TimerPresenter {


    public void checkWeightModeResult(String data, QModeCallback callback) {
        if ( data.contains(DeviceOrders_2202.orders_s_animal0)) {//当前为动物模式--不可切换
             callback.ok(3);
            resetTask();
        }else if ( data.contains(DeviceOrders_2202.orders_s_animal1)) {//当前为动物模式--可以切换
            callback.ok(4);
            resetTask();
        }else if ( data.contains(DeviceOrders_2202.orders_s__blance0)) {//当前为蔬菜模式--不可切换
            callback.ok(1);
            resetTask();
        } else if ( data.contains(DeviceOrders_2202.orders_s__blance1)) {//当前为蔬菜模式---可以切换
            callback.ok(2);
            resetTask();
        }
    }
}
