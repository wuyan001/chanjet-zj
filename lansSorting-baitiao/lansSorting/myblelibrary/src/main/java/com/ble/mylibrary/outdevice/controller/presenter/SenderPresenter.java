package com.ble.mylibrary.outdevice.controller.presenter;

import com.ble.mylibrary.core.DeviceOrders_1;
import com.ble.mylibrary.core.DeviceOrders_2202;
import com.ble.mylibrary.core.DeviceParameter;
import com.ble.mylibrary.interfaces.ClearPeelCallback;
import com.ble.mylibrary.interfaces.DeviceOrdersCallback;
import com.ble.mylibrary.interfaces.DeviceSetOrdersCallback;
import com.ble.mylibrary.interfaces.MaxPeelCallback;
import com.ble.mylibrary.interfaces.MaxWeightCallback;
import com.ble.mylibrary.interfaces.ModeCallback;
import com.ble.mylibrary.interfaces.PeelCallback;
import com.ble.mylibrary.interfaces.PowerCallback;
import com.ble.mylibrary.interfaces.ResetNameCallback;
import com.ble.mylibrary.interfaces.SensorTypeCallback;
import com.ble.mylibrary.interfaces.SleepCallback;
import com.ble.mylibrary.interfaces.ZeroCallback;
import com.ble.mylibrary.interfaces.ZeroRangeCallback;
import com.ble.mylibrary.interfaces.ZeroSpeedCallback;
import com.ble.mylibrary.interfaces.ZhipiCallback;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * author: lsg
 * date: On 2020/2/6
 */
public class SenderPresenter extends TimerPresenter {
    public  void checkSetPeelDataResult(String data,ZhipiCallback zhipiCallback) {
        if (data.contains(DeviceOrders_2202.orders_s_succ)){
            zhipiCallback.ok();
            resetTask();
        } else if (data.contains(DeviceOrders_2202.order_s_faild_zhipi_1)) {
            zhipiCallback.err(2);
            resetTask();
        } else if (data.contains(DeviceOrders_2202.order_s_faild_zhipi_2)) {
            zhipiCallback.err(3);
            resetTask();
        } else if (data.contains(DeviceOrders_2202.order_s_faild_zhipi_3)) {
            zhipiCallback.err(4);
            resetTask();
        } else if (data.contains(DeviceOrders_2202.order_s_faild_zhipi_4)) {
            zhipiCallback.err(5);
            resetTask();
        }else if (data.contains(DeviceOrders_1.order_s_zp_failed1)){
            zhipiCallback.err(2);
            resetTask();
        } else if (data.contains(DeviceOrders_1.order_s_zp_failed3)){
            zhipiCallback.err(3);
            resetTask();
        }
//        else if (data.contains(DeviceOrders_1.order_s_zp_failed2)){
//            zhipiCallback.err(3);
//            resetTask();
//        }

//        else if (data.contains(DeviceOrders_1.order_s_zp_failed4)){
//            zhipiCallback.err(5);
//            resetTask();
//        }

    }


    public void checkChangeModeResult(String data, ModeCallback callback) {
        if ( data.contains(DeviceOrders_2202.orders_s_succ)) {//动物模式设置成功
            callback.ok();
            resetTask();
        }
    }


    public void checkZeroResult(String data, ZeroCallback callback) {
          if (data.contains(DeviceOrders_1.orders_s_succ_zero) ||data.contains(DeviceOrders_2202.orders_s_succ)){
              callback.ok();
              resetTask();
          }  else if (data.contains(DeviceOrders_1.orders_s_faild_zero)||data.contains(DeviceOrders_2202.orders_s_faild_zero1)){
              callback.err(2);
              resetTask();
          }else if (data.contains(DeviceOrders_2202.orders_s_faild_zero2)){
              callback.err(3);
              resetTask();
          }

    }
    public void checkPeelResult(String data, PeelCallback callback) {
        if (data.contains(DeviceOrders_2202.orders_s_succ)|| data.contains(DeviceOrders_1.orders_s_succ_peel)){
           // PeelMode peelMode = DataWatchUtils.getPeel(data);//获取皮重类型和皮重值
           // float  peel_data = null == peelMode? 0f: peelMode.getData() ;
           // callback.ok(peel_data);
            callback.ok();
            resetTask();
        }else if (data.contains(DeviceOrders_1.orders_s_faild_peel) ||data.contains(DeviceOrders_2202.orders_s_faild_peel1)){
            callback.err(2);
            resetTask();
        }else if (data.contains(DeviceOrders_2202.orders_s_faild_peel2)){
            callback.err(3);
            resetTask();
        }else if (data.contains(DeviceOrders_2202.orders_s_faild_peel3)){
            callback.err(4);
            resetTask();
        }else if (data.contains(DeviceOrders_2202.orders_s_faild_peel4)){
            callback.err(5);
            resetTask();
        }
    }
 

    public void checkClearPeelResult(String data, ClearPeelCallback callback) {
        if (data.contains(DeviceOrders_2202.orders_s_succ)||data.contains(DeviceOrders_1.orders_s_succ_clear_peel)){
            callback.ok();
            resetTask();
        }else if (data.contains(DeviceOrders_1.orders_s_faild__clear_peel)){
            callback.err(0);
            resetTask();
        }
    }

    public void checkResetName(String data, ResetNameCallback callback) {
        if (data.contains(DeviceOrders_2202.orders_s__succ_resetname)){
            callback.ok();
            resetTask();
        }
    }

    public void checkPowerResult(String data, PowerCallback callback) {
        if (data.contains(DeviceOrders_2202.orders_s_succ)){
            callback.ok();
            resetTask();
        }
    }

    public void checkSleepResult(String data, SleepCallback callback) {
        if (data.contains(DeviceOrders_2202.orders_s_succ)){
            callback.ok();
            resetTask();
        }
    }
    public void checkMaxPeel(String data, MaxPeelCallback callback) {
     Pattern maxpeel_pattern = Pattern.compile("T_max=(\\d{5})");
        StringBuilder sb = new StringBuilder();
        Matcher m = maxpeel_pattern.matcher(data);
        if (m.find()){
            String max_tare = m.group(1);
            sb.append(max_tare);
            sb.insert(5 - DeviceParameter.POINT_NUM, ".");
            Float bb = Float.parseFloat(sb.toString());
            callback.ok(bb);
            resetTask();
        }

    }
    public void checkMaxWeight(String data, MaxWeightCallback callback) {
        Pattern maxpeel_pattern = Pattern.compile("rPA_MAX=(\\d{5})");
        StringBuilder sb = new StringBuilder();
        Matcher m = maxpeel_pattern.matcher(data);
        if (m.find()){
            String max_tare = m.group(1);
            sb.append(max_tare);
            sb.insert(5 - DeviceParameter.POINT_NUM, ".");
            Float bb = Float.parseFloat(sb.toString());
            callback.ok(bb);
            resetTask();
        }

    }

    public void checkZeroRange(String data, ZeroRangeCallback callback) {
        Pattern maxpeel_pattern = Pattern.compile("Z_max=(\\d{5})");
        StringBuilder sb = new StringBuilder();
        Matcher m = maxpeel_pattern.matcher(data);
        if (m.find()){
            String max_tare =m.group(1);
            sb.append(max_tare);
            sb.insert(5 - DeviceParameter.POINT_NUM, ".");
            Float bb = Float.parseFloat(sb.toString());
            callback.ok(bb);
            resetTask();
        }

    }
    public void checkZeroSpeed(String data, ZeroSpeedCallback callback) {
        Pattern maxpeel_pattern = Pattern.compile("Z_s=(\\d)");
        Matcher m = maxpeel_pattern.matcher(data);
        if (m.find()){
            String max_tare = m.group(1);
            int zs =Integer.parseInt(max_tare);
            callback.ok(zs);
            resetTask();
        }

    }
    public void checkSensorType(String data, SensorTypeCallback callback) {
        Pattern maxpeel_pattern = Pattern.compile("Load:(\\d)");
        Matcher m = maxpeel_pattern.matcher(data);
        if (m.find()){
            String max_tare = m.group(1);
            int zs =Integer.parseInt(max_tare);
            callback.ok(zs);
            resetTask();
        }

    }
    public void checkNormalResult(String data, DeviceSetOrdersCallback callback) {
        if (data.contains(DeviceOrders_2202.orders_s_succ)){
            callback.ok();
            resetTask();
        }  else if (data.contains(DeviceOrders_2202.orders_s_error)){
            callback.err(DeviceOrdersCallback.faild_code_faile);
            resetTask();
        }

    }
}

















