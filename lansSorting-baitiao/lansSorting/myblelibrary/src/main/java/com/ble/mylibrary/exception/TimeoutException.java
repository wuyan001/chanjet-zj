package com.ble.mylibrary.exception;

import com.ble.mylibrary.common.BleExceptionCode;

/**
 * Created by lsg on 2018/2/28.
 * 连接超时---连接次数尝试完后,判断超时
 */

public class TimeoutException extends BleException {
    public TimeoutException() {
        super(BleExceptionCode.TIMEOUT, "连接超时");
    }
}
