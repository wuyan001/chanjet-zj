package com.ble.mylibrary.common;

/**
 * Created by lsg on 2018/2/27.
 */

public class BleConstant {
    public static final int DEFAULT_SCAN_TIME =2000;
    public static final int DEFAULT_CONNECT_TIME = 1000;
    public static final int DEFAULT_RETRY_COUNT =3;//连接重试次数
    public static final int DEFAULT_RETRY_INTERVAL =1000;//连接重试间隔

    public static final int MSG_CONNECT_TIMEOUT=0x01;//连接超时---连接一次的时间
    public static final int MSG_CONNECT_RETRY=0x02;//连接重试
    public static final int DEFAULT_RESPONSE_TIME = 500;//获取设备响应的超时时间


}
