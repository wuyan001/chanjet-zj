package com.ble.mylibrary.outdevice.system;

import android.content.Context;
import android.widget.Toast;

import com.ble.mylibrary.core.DeviceOrders_2202;
import com.ble.mylibrary.interfaces.ReceviCallback;
import com.ble.mylibrary.utils.UiUtils;

public class SystemReceiveCallback implements ReceviCallback {
    private final Context context;

    public SystemReceiveCallback(Context context) {
        this.context = context;
    }

    @Override
    public void onRecive(byte[] value) {
        String data = new String(value);
       // Log.i("eee",data);
        syncData(data);
    }

    private void syncData(String data) {
        if (data.matches(DeviceOrders_2202.SysTemOrders.order_call_regex_xianxing)){
            UiUtils.runOnMainThread(() -> Toast.makeText(context,"线性补偿参数为::"+data,Toast.LENGTH_SHORT).show());
        }else if (data.startsWith(DeviceOrders_2202.SysTemOrders.order_call__zero)){
            UiUtils.runOnMainThread(() -> Toast.makeText(context,"零点内码::"+data,Toast.LENGTH_SHORT).show());
        }






























    }

    @Override
    public void onRssi(int rssi) {

    }
}
