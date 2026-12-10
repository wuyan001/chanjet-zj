package com.ble.mylibrary.interfaces;

/**
 * author: lsg
 * date: On 2020/2/5
 * 默认0:没有返回错误代码
 */
public interface ZhipiCallback extends DeviceSetOrdersCallback{
    /**
     * 有称重皮存在,添加数字皮失败
     */
    int faild_zhipi_code_1 = 0x1E;
    /**
     *有数字皮存在,添加称重皮失败
     */
    int faild_zhipi_code_2 = 0x2E;
    /**
     *重量不稳定,添加数字皮失败
     */
    int faild_zhipi_code_3 = 0x3E;



}
