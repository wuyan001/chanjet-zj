package com.ble.mylibrary.interfaces;

import com.ble.mylibrary.core.DeviceOrders_2202;

/**
 * Created by lsg on 2020/1/7.
 */

public enum SleepLevel {
    LEVEL1(DeviceOrders_2202.Orders.order_sleep1),LEVEL2(DeviceOrders_2202.Orders.order_sleep2),LEVEL3(DeviceOrders_2202.Orders.order_sleep3),LEVEL4(DeviceOrders_2202.Orders.order_sleep4);

    private final String order;

    SleepLevel(String order) {
        this.order = order;
    }

    public String getOrder() {
        return order;
    }
}
