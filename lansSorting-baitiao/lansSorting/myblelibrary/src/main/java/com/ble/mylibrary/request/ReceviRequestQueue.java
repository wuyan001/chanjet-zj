package com.ble.mylibrary.request;

import com.ble.mylibrary.interfaces.ReceviCallback;

import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Created by lsg on 2018/2/26.
 * 接收数据请求队列
 */

public class ReceviRequestQueue implements IRequestQueue<ReceviCallback> {

    LinkedHashMap<String, ReceviCallback> map = new LinkedHashMap<>();
     private static ReceviRequestQueue instance;
    private ReceviRequestQueue() {
    }
    public static ReceviRequestQueue getInstance(){
        if (instance == null){
            synchronized (ReceviRequestQueue.class){
                instance = new ReceviRequestQueue();
            }
        }
        return instance;
    }

    @Override
    public void set(String key, ReceviCallback ReceviCallback) {
        map.put(key, ReceviCallback);
    }

    @Override
    public ReceviCallback get(String key) {
        return map.get(key);
    }
    public HashMap<String, ReceviCallback> getMap(){
        return map;
    }
    public void removeRequest(String key){
        ReceviCallback remove = map.remove(key);
        //  return remove == null;
    }
}































