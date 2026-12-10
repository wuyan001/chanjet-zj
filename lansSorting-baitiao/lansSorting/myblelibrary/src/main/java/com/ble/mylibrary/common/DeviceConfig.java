package com.ble.mylibrary.common;

/**
 * Created by lsg on 2018/2/27.
 * 连接超时---从开始连接,在规定时间内没连上,认为连接超时
 * 连接失败---远方设备不存在,地址错误
 * 非法设备(uuid不对应,不是本公司产品)----------走到了发现服务成功方法中,但uui不对应,同时取消重连,取消超时
 * 远方设备不存在(地址错误)------先连接超时-->连接失败
 * 连接失败与连接超时,都不需要重连----连接断开,才需要重连
 */

public class DeviceConfig {
    private long scanTimeout = BleConstant.DEFAULT_SCAN_TIME;//扫描超时时间(毫秒)
    private int connectTimeout = BleConstant.DEFAULT_CONNECT_TIME;//连接超时时间(毫秒)---连接重试次数完成后,再判断超时
    private int maxConnectCount = 1;//最大连接设备数量
    private int responseTimeout = BleConstant.DEFAULT_RESPONSE_TIME;//响应时间
    private boolean autoConnect = true;//是否自动连接
    private boolean disAutoConnect = true;//断开是否自动自动重连

    private static DeviceConfig instance;
    public int getMaxConnectCount() {
        return maxConnectCount;
    }
    public DeviceConfig setMaxConnectCount(int maxConnectCount) {
        this.maxConnectCount = maxConnectCount;
        return this;
    }
    private DeviceConfig() {

    }
    public static DeviceConfig getInstance() {
        if (instance == null) {
            synchronized (DeviceConfig.class) {
                instance = new DeviceConfig();
            }
        }
        return instance;
    }
    public long getScanTimeout() {
        return scanTimeout;
    }
    public DeviceConfig setScanTimeout(long scanTimeout) {
        this.scanTimeout = scanTimeout;
        return this;
    }
    public int getConnectTimeout() {
        return connectTimeout;
    }
    public DeviceConfig setConnectTimeout(int connectTimeout) {
        this.connectTimeout = connectTimeout;
        return this;
    }
    public DeviceConfig setResponseTimeout(int responseTimeout) {
        this.responseTimeout = responseTimeout;
        return this;
    }
    public int getResponseTimeout() {
        return responseTimeout;
    }

    public boolean isAutoConnect() {
        return autoConnect;
    }

    public DeviceConfig setBleAutoConnect(boolean autoConnect) {
        this.autoConnect = autoConnect;
        return this;

    }

    public boolean isDisAutoConnect() {
        return disAutoConnect;
    }

    public DeviceConfig setDisAutoConnect(boolean disAutoConnect) {
        this.disAutoConnect = disAutoConnect;
        return this;
    }
}
