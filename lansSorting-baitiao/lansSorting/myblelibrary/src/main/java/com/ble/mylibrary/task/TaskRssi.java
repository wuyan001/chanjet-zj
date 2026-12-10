package com.ble.mylibrary.task;

import com.ble.mylibrary.manager.VisBle;
import com.ble.mylibrary.outdevice.LScaleHelper;

/**
 * Created by lsg on 2018/2/28.
 */

public class TaskRssi implements Runnable {
    @Override
    public void run() {
       while(true){
           try {
               Thread.sleep(1000);
               if (!LScaleHelper.getInstance().isUsbDevice()) {
                   VisBle.getInstance().scanRssi();
               }
           } catch (InterruptedException e) {
               e.printStackTrace();
           }
       }

    }
}
