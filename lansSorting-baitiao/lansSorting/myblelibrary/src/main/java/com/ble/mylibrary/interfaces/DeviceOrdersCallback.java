package com.ble.mylibrary.interfaces;

/**
 * author: lsg
 * date: On 2020/2/7
 */
public interface DeviceOrdersCallback {
    int faild_code_timerout = 0xff;//超时
    int faild_code_faile = -0xff;//设置失败
    int faild_code_timerout1 = 0xee;//旧版本成功,没有返回--但有错误返回---(计时器时间到后,取消计时器)
    /**
     * 写入失败
     */
    void err(int state);

}
