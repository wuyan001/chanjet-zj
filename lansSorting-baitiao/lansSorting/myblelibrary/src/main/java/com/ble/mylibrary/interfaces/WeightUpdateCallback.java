package com.ble.mylibrary.interfaces;

import java.math.BigDecimal;

////称重回调⽅法
public interface WeightUpdateCallback {
    //weight=重量,isStable=是否稳定,isTared=是否去⽪,isZero=是否零点,originalWeight=
    // 带有单位的重量,error=是否出错
    public void onWeightUpdate(BigDecimal weight, boolean isStable, boolean
            isTared, boolean isZero, PeelMode peelMode,int dataStatus, boolean error);

    void onrssi(int rssi);
}
