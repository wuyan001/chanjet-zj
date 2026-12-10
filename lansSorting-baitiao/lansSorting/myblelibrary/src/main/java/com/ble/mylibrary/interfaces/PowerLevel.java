package com.ble.mylibrary.interfaces;

import com.ble.mylibrary.core.DeviceOrders_2202;

/**
 * Created by lsg on 2020/1/7.
 */

public enum PowerLevel {
    LEVEL1(DeviceOrders_2202.Orders.order_power_0),LEVEL2(DeviceOrders_2202.Orders.order_power_1),LEVEL3(DeviceOrders_2202.Orders.order_power_2),LEVEL4(DeviceOrders_2202.Orders.order_power_3);

    private final String order;

    PowerLevel(String order) {
        this.order = order;
    }

    public String getOrder() {
        return order;
    }
}
