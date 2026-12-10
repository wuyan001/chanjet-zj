package com.ble.mylibrary.outdevice.system;

import android.content.Context;
import android.widget.Toast;

import com.ble.mylibrary.LansManager;
import com.ble.mylibrary.core.DeviceOrders_2202;
import com.ble.mylibrary.core.DeviceParameter;
import com.ble.mylibrary.outdevice.BleManager;


public class LSSystemHelper {
    private static LSSystemHelper helper;
    private static Context context;

    public static synchronized LSSystemHelper getInstance() {
        if (helper == null) {
            helper = new LSSystemHelper();
        }
        return helper;
    }

    private LSSystemHelper() {
        LansManager.registReceiveListenter("system", new SystemReceiveCallback(context));
    }

    public static void setContext(Context context2) {
        context = context2;
    }

    //线性参数查询
    public void queryArgLinear() {
        if (isConnected()) {
            if (DeviceParameter.ble_version_curr_int >= DeviceParameter.ble_verson_2202) {
                BleManager.send(DeviceOrders_2202.SysTemOrders.order_q_xianxing.getBytes(), null);
            } else {
                Toast.makeText(context, "当前版本不支持", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, "请先连接设备", Toast.LENGTH_SHORT).show();
        }
    }
    //查询零点内码值
    public void queryCoreZero() {
        if (isConnected()) {
            if (DeviceParameter.ble_version_curr_int >= DeviceParameter.ble_verson_2202) {
                BleManager.send(DeviceOrders_2202.SysTemOrders.order_q_zero.getBytes(), null);
            } else {
                Toast.makeText(context, "当前版本不支持", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, "请先连接设备", Toast.LENGTH_SHORT).show();
        }
    }



    //是否允许模式切换---
    public void setModeChange(boolean b) {
        if (isConnected()) {
            if (DeviceParameter.ble_version_curr_int >= DeviceParameter.ble_verson_2202) {
                if (b){
                    BleManager.send(DeviceOrders_2202.SysTemOrders.order_s_mode_allow.getBytes(), null);
                }else{
                    BleManager.send(DeviceOrders_2202.SysTemOrders.order_s_model_allow_dis.getBytes(), null);
                }
            } else {
                Toast.makeText(context, "当前版本不支持", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, "请先连接设备", Toast.LENGTH_SHORT).show();
        }
    }
    //是否允许单位切换---公斤和市斤切换
    public void setUnitChange(boolean b) {
        if (isConnected()) {
            if (DeviceParameter.ble_version_curr_int >= DeviceParameter.ble_verson_2202) {
                if (b){
                    BleManager.send(DeviceOrders_2202.SysTemOrders.order_s_unit_allow.getBytes(), null);
                }else{
                    BleManager.send(DeviceOrders_2202.SysTemOrders.order_s_unit_allow_dis.getBytes(), null);
                }
            } else {
                Toast.makeText(context, "当前版本不支持", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, "请先连接设备", Toast.LENGTH_SHORT).show();
        }
    }

    //写入线性补偿参数
    public void setArgLiner(String argLiner) {
        if (isConnected()) {
            if (DeviceParameter.ble_version_curr_int >= DeviceParameter.ble_verson_2202) {
                String order = String.format(DeviceOrders_2202.SysTemOrders.order_s_xianxing,argLiner);
                BleManager.send(order.getBytes(), null);
            } else {
                Toast.makeText(context, "当前版本不支持", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(context, "请先连接设备", Toast.LENGTH_SHORT).show();
        }
    }


    private   boolean isConnected() {
        boolean bleConnect = LansManager.isBleConnect();
        boolean usbConnect = LansManager.isUsbConnect();
        return  bleConnect||usbConnect;
    }


}



























