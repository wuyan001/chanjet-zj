package com.ble.mylibrary.outdevice.controller;

import com.ble.mylibrary.LansManager;
import com.ble.mylibrary.core.DeviceOrders_1;
import com.ble.mylibrary.core.DeviceOrders_2202;
import com.ble.mylibrary.core.DeviceParameter;
import com.ble.mylibrary.interfaces.ClearPeelCallback;
import com.ble.mylibrary.interfaces.DeviceSetOrdersCallback;
import com.ble.mylibrary.interfaces.MaxPeelCallback;
import com.ble.mylibrary.interfaces.MaxWeightCallback;
import com.ble.mylibrary.interfaces.ModeCallback;
import com.ble.mylibrary.interfaces.PeelCallback;
import com.ble.mylibrary.interfaces.PowerCallback;
import com.ble.mylibrary.interfaces.PowerLevel;
import com.ble.mylibrary.interfaces.ReceviCallback;
import com.ble.mylibrary.interfaces.ResetNameCallback;
import com.ble.mylibrary.interfaces.SensorTypeCallback;
import com.ble.mylibrary.interfaces.SleepCallback;
import com.ble.mylibrary.interfaces.SleepLevel;
import com.ble.mylibrary.interfaces.WeightMode;
import com.ble.mylibrary.interfaces.ZeroCallback;
import com.ble.mylibrary.interfaces.ZeroRangeCallback;
import com.ble.mylibrary.interfaces.ZeroSpeedCallback;
import com.ble.mylibrary.interfaces.ZhipiCallback;
import com.ble.mylibrary.outdevice.BleManager;
import com.ble.mylibrary.outdevice.controller.presenter.SenderPresenter;
import com.ble.mylibrary.utils.DataWatchUtils;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * author: lsg
 * date: On 2020/2/5
 */
public class DeviceSender {
    private ReceviCallback receiveCallback = new ReceviCallback() {
        @Override
        public void onRecive(byte[] value) {

//               String data = Arrays.toString(value);
//            String data = DataWatchUtils.getStringFromByte(value);
            String data = new String(value);
//            LogUtils.i("blesender","data:::"+data);
            if (zhipiCallback != null) {//设置置皮量后的回调
               presenter.checkSetPeelDataResult(data,zhipiCallback);
            }
            if (modeCallback != null){//切换称重模式后的回调
                presenter.checkChangeModeResult(data,modeCallback);
            }
            if (zeroCallback != null){//置零
                presenter.checkZeroResult(data,zeroCallback);
            }
            if (resetNameCallback != null){//重置名称
                presenter.checkResetName(data,resetNameCallback);
            }
            if (peelCallback != null){//去皮
                presenter.checkPeelResult(data,peelCallback);
            }
            if (clearPeelCallback != null){//清除皮重
                presenter.checkClearPeelResult(data,clearPeelCallback);
            }
            if (maxPeelCallback != null){//查询最大去皮量
                presenter.checkMaxPeel(data,maxPeelCallback);
            }
            if (maxWeightCallback != null){//查询最大量程
                presenter.checkMaxWeight(data,maxWeightCallback);
            }
            if (zeroSpeedCallback != null){//零点跟踪速度
                presenter.checkZeroSpeed(data,zeroSpeedCallback);
            }
            if (zeroRangeCallback != null){//零点范围
                presenter.checkZeroRange(data,zeroRangeCallback);
            }
            if (normalcallback != null){//设置传感器类型,
                presenter.checkNormalResult(data,normalcallback);
            }
            if (sensorTypeCallback != null){//传感器类型
                presenter.checkSensorType(data,sensorTypeCallback);
            }
            if (powercallback != null){//设置功率
                presenter.checkPowerResult(data,powercallback);
            }
            if (sleepCallback != null){//设置休眠
                presenter.checkSleepResult(data,sleepCallback);
            }

        }

        @Override
        public void onRssi(int rssis) {
        }
    };


    private SenderPresenter presenter;
    private PowerCallback powercallback;
    private SleepCallback sleepCallback;

    public DeviceSender(SenderPresenter senderPresenter) {
        this.presenter = senderPresenter;
        LansManager.registReceiveListenter("sender", receiveCallback);

    }
    /**
     * 回调接口
     */
    private ZhipiCallback zhipiCallback;
    private ModeCallback modeCallback;
    private ZeroCallback zeroCallback;
    private ResetNameCallback resetNameCallback;
    private PeelCallback peelCallback;
    private MaxPeelCallback maxPeelCallback;
    private ZeroRangeCallback zeroRangeCallback;
    private SensorTypeCallback sensorTypeCallback;
    private DeviceSetOrdersCallback normalcallback;
    private MaxWeightCallback maxWeightCallback;
    private ZeroSpeedCallback zeroSpeedCallback;
    private ClearPeelCallback clearPeelCallback;


    /**
     * 3.设置置皮量
     */
    public void set_zpData2(String zhipi_data, ZhipiCallback callback) {
        String zs = zhipi_data;
        String xs = "";
        if (zhipi_data.contains(".")) {
            int i = zhipi_data.indexOf(".");
            zs = zhipi_data.substring(0, i);
            xs = zhipi_data.substring(i + 1);
        }
        if (xs.length() > DeviceParameter.POINT_NUM){
            callback.err(6);
            return;

        }
        if (zhipi_data.length() >= 7){
            callback.err(6);
            return;
        }
        this.zhipiCallback = callback;//开启计时
        String order_pre = "";
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2202){
            order_pre = DeviceOrders_1.order_zp;
        }else{
            order_pre = DeviceOrders_2202.Orders.order_dz_peel;

        }
        DataWatchUtils.set_zpData(order_pre,zs,xs);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                zhipiCallback = null;
            }
        });
    }
    public void set_zpData(String zhipi_data, ZhipiCallback callback) {
//        String pattern = "\\.?0*$";  // 新的正则表达式，匹配小数点后的零
//        Pattern regex = Pattern.compile(pattern);
//        Matcher matcher = regex.matcher(zhipi_data);
//        String formattedData = matcher.replaceAll(""); //2.1900--2.19  ;   2.1000 -- 2.1
//        String[] split = formattedData.split("\\.");
//        if (split.length > 1){
//            String s = split[1];
//            if (s.length() > DeviceParameter.POINT_NUM){
//                //输入不符合规则--请输入2位小数
//                //秤是一位小数,但是输入了两位小数
//                callback.err(99);
//                return;
//            }
//        }
        int index = zhipi_data.indexOf(".");
        if (index != -1){
            int num = zhipi_data.length() - (index+1);
            if (num > DeviceParameter.POINT_NUM){
                //秤是一位小数,但是输入了两位小数
                callback.err(99);
                return;
            }
        }
        String order =    new BigDecimal(zhipi_data).setScale(DeviceParameter.POINT_NUM).toPlainString();
      if (order.contains(".")){
          order = order.replace(".", "");
      }
      int add_0 = 5 - order.length();
      if (add_0 > 0 ){
          for (int i = 0 ; i < add_0; i ++){
              order = "0"+order;
          }
      }
     if (order.length() > 5){
         callback.err(6); //输入的去去皮值错误
         return;
     }
        this.zhipiCallback = callback;//开启计时
        String order_pre = "";
        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2202){
            order_pre = DeviceOrders_1.order_zp;
        }else{
            order_pre = DeviceOrders_2202.Orders.order_dz_peel;

        }
        String  order_zhipi = String.format(order_pre,order);
        BleManager.send(order_zhipi.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                zhipiCallback = null;
            }
        });
    }
    /**
     * 6.切换称重模式(动物,一般)
     */
    public void setWeightMode(WeightMode weightMode, ModeCallback callback) {
           this.modeCallback = callback;
           String orders = DeviceOrders_2202.Orders.order_mode_blance;//默认一般模式
           if (weightMode == WeightMode.ANIMAL){ //动物模式
                  orders = DeviceOrders_2202.Orders.order_mode_animal;
           }else if (weightMode == WeightMode.BLANCE){//一般模式
                   orders = DeviceOrders_2202.Orders.order_mode_blance;
           }
        BleManager.send(orders.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                modeCallback = null;
            }
        });
    }

    /**
     * 8.置零
     */
    public void setZero(ZeroCallback callback) {

        this.zeroCallback = callback;


        BleManager.send(DeviceOrders_2202.Orders.order_zero.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                zeroCallback = null;
            }
        });
    }

     public void sendData(String data){
         BleManager.send(data.getBytes(), null);

     }

    /**
     * 蓝牙名称必须为8位
     */
    public void resetName(final String bleName, ResetNameCallback callback) {

        if (bleName.length() != 8 ){
            callback.err(2);
            return;
        }
        new Thread(){
            @Override
            public void run() {
                try {
                    BleManager.send(DeviceOrders_2202.Orders.order_resetname.getBytes(), null);
                    sleep(600);
                    BleManager.send(("BN"+bleName).getBytes(), null);

                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }.start();
        this.resetNameCallback = callback;
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                resetNameCallback = null;
            }
        });
    }



    
    
    
    
    /**
     * 9.去皮
     */
    public void setPeel(PeelCallback callback) {
        this.peelCallback = callback;
        BleManager.send(DeviceOrders_2202.Orders.order_peel.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                peelCallback = null;
            }
        });
    }
    /**
     * 9.查询最大去皮量
     */
    public void queryMaxTare(MaxPeelCallback callback) {
        this.maxPeelCallback = callback;
        BleManager.send(DeviceOrders_2202.Orders.order_request_maxqupi.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                maxPeelCallback = null;
            }
        });
    }
    /**
     * 10.查询零点范围
     */
    public void queryZeroRange(ZeroRangeCallback callback) {
        this.zeroRangeCallback = callback;
        BleManager.send(DeviceOrders_2202.Orders.order_request_zerorange.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                zeroRangeCallback = null;
            }
        });
    }
    /**
     * 10.查询传感器类型
     */
    public void querySensormodel(SensorTypeCallback callback) {
        this.sensorTypeCallback = callback;
        BleManager.send(DeviceOrders_2202.Orders.order_request_sensortype.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                sensorTypeCallback = null;
            }
        });
    }
    /**
     * 10.设置传感器类型
     */
    public void setSensormodel(int type,DeviceSetOrdersCallback callback) {
        this.normalcallback = callback;
        String  order = String.format(DeviceOrders_2202.Orders.order_s_sensortype,type);
        BleManager.send(order.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                normalcallback = null;
            }
        });
    }
    /**
     * 10.设置最大去皮量
     */
    public void setMaxtare(float maxtare,DeviceSetOrdersCallback callback) {
        this.normalcallback = callback;
        String maxtar_s = new BigDecimal(maxtare+"").setScale(DeviceParameter.POINT_NUM).toPlainString();
        String order_five = maxtar_s.replace(".", "");
        String result_five = String.format(Locale.CHINA,"%05d", Integer.parseInt(order_five));
        String  order = String.format(DeviceOrders_2202.Orders.order_s_maxtare,result_five);
        BleManager.send(order.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                normalcallback = null;
            }
        });
    }
    /**
     * 10.设置零点范围
     */
    public void setZeroRange(float maxtare,DeviceSetOrdersCallback callback) {
        this.normalcallback = callback;
        String maxtar_s = new BigDecimal(maxtare+"").setScale(DeviceParameter.POINT_NUM).toPlainString();
        String order_five = maxtar_s.replace(".", "");
        String result_five = String.format(Locale.CHINA,"%05d", Integer.parseInt(order_five));
        String  order = String.format(DeviceOrders_2202.Orders.order_s_maxzero,result_five);
        BleManager.send(order.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                normalcallback = null;
            }
        });
    }
    /**
     * 10.设置零点速度
     */
    public void setZeroSpeed(int maxtare,DeviceSetOrdersCallback callback) {
        this.normalcallback = callback;
        String  order = String.format(DeviceOrders_2202.Orders.order_s_zerospeed,maxtare);
        BleManager.send(order.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                normalcallback = null;
            }
        });
    }
    /**
     * 10.查询最大量程
     */
    public void queryZeroSpeed(ZeroSpeedCallback callback) {
        this.zeroSpeedCallback = callback;
        BleManager.send(DeviceOrders_2202.Orders.order_request_zerospeed.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                zeroSpeedCallback = null;
            }
        });
    }
    /**
     * 11.零点跟踪速度
     */
    public void queryMaxWeight(MaxWeightCallback callback) {
        this.maxWeightCallback = callback;
        BleManager.send(DeviceOrders_2202.Orders.order_request_maxweight.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                maxWeightCallback = null;
            }
        });
    }
    /**
     * 10.清除皮重
     */
    public void setClearPeel(ClearPeelCallback callback) {
        this.clearPeelCallback = callback;
        BleManager.send(DeviceOrders_2202.Orders.order_clear_peel.getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                clearPeelCallback = null;
            }
        });
    }


    public void setPower(PowerLevel lever, PowerCallback callback) {
        this.powercallback = callback;
        BleManager.send(lever.getOrder().getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                powercallback = null;
            }
        });
    }

    public void setSleep(SleepLevel level, SleepCallback callback) {
        this.sleepCallback = callback;
        BleManager.send(level.getOrder().getBytes(), null);
        presenter.startTimer(callback, new CloseCallback() {
            @Override
            public void close() {
                powercallback = null;
            }
        });
    }
}























