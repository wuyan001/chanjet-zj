package com.ble.mylibrary.impl;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanRecord;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;

import com.ble.mylibrary.common.DeviceConfig;
import com.ble.mylibrary.interfaces.ScanCallback;
import com.ble.mylibrary.manager.VisBle;
import com.ble.mylibrary.outdevice.LScaleHelper;
import com.ble.mylibrary.utils.LogUtils;
import com.ble.mylibrary.utils.LogsFileUtils;
import com.ble.mylibrary.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by lsg on 2018/2/26.
 */

public abstract class ScanCallbackImpl extends android.bluetooth.le.ScanCallback {
    private boolean isScanning = false;//是否是扫描中
    private boolean scan = false;//是否要扫描
    private Handler mHandler = UiUtils.getMainHandler();
//    private boolean isReceiverRegistered = false;
    private ArrayList<BluetoothDevice> devices = new ArrayList<>();


//    private final BroadcastReceiver receiver = new BroadcastReceiver() {
//        public void onReceive(Context context, Intent intent) {
//            String action = intent.getAction();
//            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
//                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
//                String deviceName = device.getName();
//                Log.i("lsg2", "找到设备：："+device.getName()+"//"+device.getAddress());
//                if (deviceName != null){
//                    if (!devices.contains(device) && !TextUtils.isEmpty(device.getName())) {//添加过滤条件
//                        devices.add(device);
//                        onScanning(device, -1, null);
//                    }
//                }
//            }
//        }
//    };




    /**
     * 此处扫描回调是子线程中
     * 此处搜到的是ble蓝牙---带有蓝牙的手机是搜不到的
     */

    @Override
    public void onScanResult(int callbackType, ScanResult result) {
        super.onScanResult(callbackType, result);
        final BluetoothDevice device = result.getDevice();
        final int rssi = result.getRssi();
        final ScanRecord scanRecord = result.getScanRecord();
        LogUtils.i("lsg", "扫描到：：" + device.getName()+"//"+device.getAddress());
        if (!devices.contains(device) && !TextUtils.isEmpty(device.getName())) {//添加过滤条件
            devices.add(device);
            onScanning(device, rssi, scanRecord.getBytes());
//            UiUtils.runOnMainThread(new Thread(new Runnable() {
//                @Override
//                public void run() {
//                    onScanning(device, rssi, scanRecord.getBytes());
//
//                }
//            }));
        }
    }

    /**
     * 由setReportDelay(100)触发此回调 //开启批处理模式--触发onBatchScanResults回调
     * 默认是0---
     */
//    @Override
//    public void onBatchScanResults(List<ScanResult> results) {
//        super.onBatchScanResults(results);
//        UiUtils.runOnMainThread(new Thread() {
//            @Override
//            public void run() {
//                for (ScanResult result : results) {
//                    final BluetoothDevice device = result.getDevice();
//                    final int rssi = result.getRssi();
//                    final ScanRecord scanRecord = result.getScanRecord();
//                    LogUtils.i("lsg", "批扫描到：：" + device.getName()+"//"+device.getAddress());
//                    if (!devices.contains(device) && !TextUtils.isEmpty(device.getName())) {//添加过滤条件
//                        devices.add(device);
//                        onScanning(device, rssi, scanRecord.getBytes());
//
//                    }
//                }
//            }
//        });
//
//    }

    @Override
    public void onScanFailed(int errorCode) {
        super.onScanFailed(errorCode);
        LogUtils.i("lsg", "扫描错误：：" + errorCode);
    }

    public ScanCallbackImpl setScan(boolean scan) {
        this.scan = scan;
        devices.clear();



        return this;
    }
    public  void scan() {
           new Thread() {
               @Override
               public void run() {
                   super.run();
                   if (scan) {//进行扫描
//            if (isScanning) {//扫描中
//                return;
//            }
                       mHandler.removeCallbacksAndMessages(null); //先移除掉




                       //开始扫描
                       isScanning = true;
                       ScanSettings settings = new ScanSettings.Builder()
                               //例如这里设置的低延迟模式，也就是更快的扫描到周围设备，相应耗电也更厉害
                               .setScanMode(ScanSettings.SCAN_MODE_LOW_POWER)
//                    .setReportDelay(intervals[0]) //开启批处理模式--触发onBatchScanResults回调
                               .build();

                       List<ScanFilter> scanFilters = new ArrayList<>();
                       BluetoothLeScanner bluetoothLeScanner = VisBle.getInstance().getBlueToothAdapter().getBluetoothLeScanner();
                       if (bluetoothLeScanner != null){
                           bluetoothLeScanner.startScan(scanFilters, settings, ScanCallbackImpl.this);
                       }else{
                           LogsFileUtils.appenText_io("开始扫描时,bluetoothLeScanner为null");
                       }

                       if (scan){
                           //保证每次扫描--只有一个runnable
                           mHandler.removeCallbacks(repeatScanRunnable);
                           mHandler.postDelayed(repeatScanRunnable, 6*1000);
                       }
                   } else {//停止扫描
                       isScanning = false;
                       mHandler.removeCallbacksAndMessages(null);
                       if (VisBle.getInstance().getBlueToothAdapter() != null) {
                           BluetoothLeScanner bluetoothLeScanner = VisBle.getInstance().getBlueToothAdapter().getBluetoothLeScanner();
                           if (bluetoothLeScanner != null){
                               bluetoothLeScanner.stopScan(ScanCallbackImpl.this);
                           }else{
                               LogsFileUtils.appenText_io("停止扫描时,bluetoothLeScanner为null2");
                           }

                       }
                   }
               }
           }.start();
    }
    // 创建一个Runnable任务
  private    Runnable repeatScanRunnable = () -> {
        Log.i("lsg2", "再次扫描");
        BluetoothLeScanner bluetoothLeScanner = VisBle.getInstance().getBlueToothAdapter().getBluetoothLeScanner();
        if (bluetoothLeScanner !=null){
            bluetoothLeScanner.stopScan(ScanCallbackImpl.this);
        }else{
            LogsFileUtils.appenText_io("停止扫描时bluetoothLeScanner为null,");
        }
      scan();
  };



    public void notSupportBleTooth() {
        err(ScanCallback.ble_errcode_bledisable);
    }

    public void notSupportBlueTooth() {
        err(ScanCallback.ble_errcode_bluetoothdisable);
    }

    public void openBlueTooth() {
        err(ScanCallback.ble_errcode_openblue);
    }

    public abstract void onScanning(BluetoothDevice device, final int rssi, final byte[] scanRecord);

    public abstract void onScanTimeEnd();

    public abstract void err(int errCode);
}






























