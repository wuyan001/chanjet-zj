package com.ble.mylibrary.exception;

import com.ble.mylibrary.common.BleExceptionCode;

/**
 * Created by lsg on 2018/2/28.
 * 异常基类---可序列化
 */

public class BleException {
    private BleExceptionCode code;
    private String description;

    public BleException(BleExceptionCode code, String description) {
        this.code = code;
        this.description = description;
    }

    public BleExceptionCode getCode() {
        return code;
    }

    public void setCode(BleExceptionCode code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
    @Override
    public String toString() {
        return "BleException{" +
                "code=" + code +
                ", description='" + description + '\'' +
                '}';
    }
}
