package com.ble.mylibrary.outdevice.controller.presenter;

import com.ble.mylibrary.common.DeviceConfig;
import com.ble.mylibrary.core.DeviceParameter;
import com.ble.mylibrary.interfaces.DeviceOrdersCallback;
import com.ble.mylibrary.outdevice.controller.CloseCallback;

import java.util.Timer;
import java.util.TimerTask;

/**
 * author: lsg
 * date: On 2020/2/7
 */
public  class TimerPresenter {
    private Timer mTimer;
    CloseCallback closeCallback;
    public TimerPresenter() {
    }

    public void startTimer(final DeviceOrdersCallback callback, CloseCallback closeCallback){
        try {
            this.closeCallback = closeCallback;
            mTimer = new Timer();
            mTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                        if (DeviceParameter.ble_version_curr_int < DeviceParameter.ble_verson_2202){
                          callback.err(callback.faild_code_timerout1); //旧版本成功,没有返回---时间到后,自动取消
                        }else{
                            callback.err(callback.faild_code_timerout); //超时
                        }
                    this.cancel();
                    resetTask();
                }
            }, DeviceConfig.getInstance().getResponseTimeout());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public  void resetTask() {
        if (mTimer != null){
            mTimer.cancel();
            mTimer.purge();
            mTimer = null;
        }
        closeCallback.close();
    }

}
