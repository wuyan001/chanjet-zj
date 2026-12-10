package com.ble.mylibrary.common;

/**
 * Created by lsg on 2018/2/28.
 * 状态描述
 */

public enum ConnectState {
    /**
     * connect_init---ConnectState的一个对象
     * 继承了enum类,不可再继承,但可实现接口
     */
    CONNECT_INIT(-1),              //连接初始化
    CONNECT_PROCESS(0x00),         //连接中
    CONNECT_SUCCESS(0x01),         //连接成功
    CONNECT_FAILURE(0x05),         //连接失败
    CONNECT_TIMEOUT(0x03),         //连接超时
    CONNECT_DISCONNECT(0x04);      //连接断开

    int code;
    ConnectState(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
































