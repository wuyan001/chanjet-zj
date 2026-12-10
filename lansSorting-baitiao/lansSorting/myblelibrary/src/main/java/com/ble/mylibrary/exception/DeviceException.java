package com.ble.mylibrary.exception;

import com.ble.mylibrary.common.BleExceptionCode;

/**
 * Created by lsg on 2018/3/2.
 * uuid不匹配,认定为非法称
 * code:
 *  0 服务错误
 *  1 特征错误
 */

public class DeviceException extends BleException {
     int code = -1;
    public DeviceException(int code) {
        super(BleExceptionCode.UUID_ERR, "uuid不匹配");
        this.code = code;
    }

    public int getErrCode() {
        return code;
    }
}
