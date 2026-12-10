package com.ble.mylibrary.request;

/**
 * Created by lsg on 2018/2/26.
 */

public interface IRequestQueue<T> {

    void set(String key, T t);
    T get(String key);
}
