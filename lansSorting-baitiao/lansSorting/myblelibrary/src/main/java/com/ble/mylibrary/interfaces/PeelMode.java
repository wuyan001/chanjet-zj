package com.ble.mylibrary.interfaces;

/**
 * Created by lsg on 2020/1/13.
 */

public enum PeelMode {
    WeightPell(1.0f), DigitPell(1.0f);
    private float data;

    PeelMode(float v) {
        this.data = v;
    }

    public float getData() {
        return data;
    }

    public void setData(float data) {
        this.data = data;
    }

}
