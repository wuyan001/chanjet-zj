package com.ble.mylibrary.manager;

import static android.bluetooth.BluetoothDevice.TRANSPORT_LE;
import static com.ble.mylibrary.common.BleConstant.MSG_CONNECT_TIMEOUT;
import static com.ble.mylibrary.common.UUid.uuid_service_s2;
import static com.ble.mylibrary.utils.UiUtils.runOnMainThread;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;

import com.ble.mylibrary.common.BleExceptionCode;
import com.ble.mylibrary.common.ConnectState;
import com.ble.mylibrary.common.DeviceConfig;
import com.ble.mylibrary.common.UUid;
import com.ble.mylibrary.core.DeviceOrders;
import com.ble.mylibrary.core.DeviceOrders_2202;
import com.ble.mylibrary.core.DeviceParameter;
import com.ble.mylibrary.exception.BleException;
import com.ble.mylibrary.exception.ConnectionException;
import com.ble.mylibrary.exception.DeviceException;
import com.ble.mylibrary.exception.TimeoutException;
import com.ble.mylibrary.impl.ScanCallbackImpl;
import com.ble.mylibrary.interfaces.ConnectCallback;
import com.ble.mylibrary.interfaces.ReceviCallback;
import com.ble.mylibrary.interfaces.ScanCallback;
import com.ble.mylibrary.interfaces.WriteCallback;
import com.ble.mylibrary.request.ReceviRequestQueue;
import com.ble.mylibrary.task.TaskRssi;
import com.ble.mylibrary.utils.LogUtils;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.UUID;

/**
 * Created by lsg on 2018/2/26.
 */

public class VisBle {
    private static VisBle instance;
    private Context context;
    private BleGattCallback mBleGattCallback;
    private BluetoothAdapter mAdapter;
    private BluetoothGatt mBluetoothGatt;
    //是否是用户手动断开
    private boolean isActiveDisconnect = false;
    //读操作请求队列
    ReceviRequestQueue mReceviRequestQueue = ReceviRequestQueue.getInstance();
    private ConnectCallback mIConnectCallback;
    private WriteCallback mWriteCallback;
    private static DeviceConfig deviceConfig = DeviceConfig.getInstance();
    ConnectState connectState = ConnectState.CONNECT_INIT;//设备连接状态描述


    private Handler mHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            if (msg.what == MSG_CONNECT_TIMEOUT && mIConnectCallback != null) {//超时
                connectState = ConnectState.CONNECT_TIMEOUT;
                reset();//reset,连接时远程设备不存在,不会进到回调中了
                mIConnectCallback.onFaild(new TimeoutException());
            }
        }
    };


    public synchronized static VisBle getInstance() {
        if (instance == null) {
            instance = new VisBle();
        }
        return instance;
    }
    private VisBle() {
    }

    boolean isSupportBle = true;
    boolean isSupportBlueTooth = true;
    private String connectAddress="";
    private String pre_connectAddress=""; //连接中的地址---是否已连上,还没结果
    private static int GATT_CONNECT_RETRY_MAX_COUNT = 3;
//    private int retryCount = 0;
    //初始化
    public VisBle init(Context context) {
        if (this.context == null && context != null) {
            this.context = context.getApplicationContext();
        }
        //  BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        BluetoothManager bluetoothManager = (BluetoothManager) this.context.getSystemService(Context.BLUETOOTH_SERVICE);



        if (bluetoothManager == null) {
            Log.e("BleLibrary", "BluetoothManager init error!");
            isSupportBlueTooth = false;
        } else {
            mAdapter = bluetoothManager.getAdapter();
            if (mAdapter == null) { //此处也可判断为需要打开蓝牙---和!mAdapter.enable同理
                Log.e("BleLibrary", "BluetoothManager init error!");
                isSupportBlueTooth = false;
            }
        }
        if (!this.context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {
            Log.e("BleLibrary", "不支持ble");
            isSupportBle = false;
        }
        mBleGattCallback = new BleGattCallback();
        new Thread(new TaskRssi()).start();
        return this;
    }

    public void scanRssi() {
        if (mBluetoothGatt != null) {
            mBluetoothGatt.readRemoteRssi();
        }
    }

    /**
     * 扫描ble设备
     */
    public void startScan(ScanCallback callback) {
        if (checkedBlue(callback))
            return;
        //开始扫描
        callback.setScan(true).scan();

    }


    /**
     * 停止扫描
     */
    public void stopScan(ScanCallback callback) {
        if ( mAdapter == null || !mAdapter.isEnabled() || checkedBlue(callback)) return;
        callback.setScan(false).scan();
    }


    /**
     * 连接设备
     */
    public synchronized void connect(BluetoothDevice device, ConnectCallback IConnectCallback) {
      if ( connectState == ConnectState.CONNECT_PROCESS || isConnected(device.getAddress())) {
            return;
        }
//        retryCount = 0;
        connectState = ConnectState.CONNECT_PROCESS;
        this.mIConnectCallback = IConnectCallback;
        sureOneToOne();
        connect(device.getAddress());

    }

    //要连接-----必须上一个地址有反馈后,才再进行下次连接
    public synchronized void connect(String address, ConnectCallback IConnectCallback) {
        if ( connectState == ConnectState.CONNECT_PROCESS || isConnected(address)) {
            return;
        }
          connectState = ConnectState.CONNECT_PROCESS;
        this.mIConnectCallback = IConnectCallback;
        sureOneToOne();//确保只连接一个-----执行这个方法,前提是已经有一个连接着的----同一个地址已经过滤掉了
        connect(address);
    }

    /**
     * 因为是一对一,所以每次连接前,都将上一个通道关闭
     */
    private void sureOneToOne() {
        if (deviceConfig.getMaxConnectCount() == 1 || null != mBluetoothGatt) {
            if (mBluetoothGatt != null) {
                isActiveDisconnect = true;//判定为主动断开,但需通知
                mBluetoothGatt.close();
                mBluetoothGatt = null;
            }
        }
    }

    /**
     * 开始连接
     * mBluetoothGatt--是gatt服务端的一个本地代理对象,是一个通道
     * 通过mBluetoothGatt这个本地代理对象,就可以与传感器上的gatt服务器通信了--mBluetoothGatt看成传感器上的gatt服务器--会有多个设备连接他的(多个平板连接一个称)--mBluetoothGatt就是称蓝牙的代理对象
     * mBluetoothGatt---和mBleGattCallback回调中的gatt是同一个,都是一样的
     */
    private synchronized void connect(String address) {
        if (mAdapter == null){
            mAdapter = BluetoothAdapter.getDefaultAdapter();
            if (mAdapter == null){
                mIConnectCallback.onFaild(new BleException(BleExceptionCode.BLUTETOOTHADAPTER_ERR,"蓝牙适配器异常"));
                return;
            }
        }




        pre_connectAddress = address;
        BluetoothDevice remoteDevice = mAdapter.getRemoteDevice(address);
        if (remoteDevice == null) {
            // TODO: 2018/2/26 地址错误
            return;
        }
        if (mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
            // TODO: 2022/9/20 超时---客户端重置了---收不到133了,那么即使再连接也无法成功
        //    mHandler.sendEmptyMessageDelayed(MSG_CONNECT_TIMEOUT, bleConfig.getConnectTimeout());

        }
     //   mBluetoothGatt = remoteDevice.connectGatt(context, false, mBleGattCallback);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            //6.0设备加上了双模式选择
            mBluetoothGatt = remoteDevice.connectGatt(context,
                    false, mBleGattCallback, TRANSPORT_LE);
        } else {
            mBluetoothGatt = remoteDevice.connectGatt(context,
                    false, mBleGattCallback);
        }

    }

    /**
     * 外部调用关闭Ble连接---要执行这个方法,前提必须是连接着的
     * notify:是否要通知断开
     */
    public synchronized void close(boolean notify) {
        if (mBluetoothGatt != null && !TextUtils.isEmpty(connectAddress)) {
            isActiveDisconnect = true;
            if (notify) {
                mBluetoothGatt.disconnect();//立马走回调
            } else {
                mBluetoothGatt.close();
                mBluetoothGatt = null;
            }
            connectAddress = "";
            //修改连接方式为no
          //  LansManager.setConnectMethod(LansManager.connect_no);
        }
    }

    /**
     * 内部连接失败,断开
     */
    public  synchronized void reset() {
        if (mBluetoothGatt != null) {
            mBluetoothGatt.disconnect();
            mBluetoothGatt.close();
            mBluetoothGatt = null;
        }
       connectAddress = "";
        DeviceParameter.reset();
        //修改连接方式为no
       // LansManager.setConnectMethod(LansManager.connect_no);
    }

    private boolean refreshDeviceCache(){
        if (mBluetoothGatt != null){
            try {
                Log.d("123", "clear gatt cache");
                BluetoothGatt localBlueToothGatt = mBluetoothGatt;
                Method localMethod = localBlueToothGatt.getClass().getMethod("refresh", new Class[0]);
                localMethod.setAccessible(true);
                Boolean bool = (Boolean) localMethod.invoke(localBlueToothGatt, new Object[0]);
                localMethod.setAccessible(false);
                return bool;
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
        return false;
    }
    private void closeGatt() {
        if (mBluetoothGatt != null) {
            mBluetoothGatt.close();
        }
    }

    /**
     * 获取已连接设备
     */
    public BluetoothDevice getConnectDevice() {
        if (mBluetoothGatt != null && !TextUtils.isEmpty(connectAddress)) {
            return mBluetoothGatt.getDevice();
        }
        return null;
    }

    /**
     * 判断某个设备是否连接着
     */
    public boolean isConnected(String address) {
        if (mBluetoothGatt == null || mAdapter == null || TextUtils.isEmpty(connectAddress))
            return false;
        return address.equals(connectAddress);
    }

    public boolean isConnected(BluetoothDevice device) {
        if (mBluetoothGatt == null || mAdapter == null || TextUtils.isEmpty(connectAddress))
            return false;
        return device.getAddress().equals(connectAddress);
    }

    /**
     * 发送数据
     */
    public synchronized void send(byte[] value, WriteCallback WriteCallback) {
        this.mWriteCallback = WriteCallback;
        if (!isEnable() ){
            if (WriteCallback != null){
            WriteCallback.onFailed(WriteCallback.FAILED_BLUETOOTH_DISABLE);
            }
            return;
        }
        if (mBluetoothGatt == null) {// TODO: 2018/2/26 连接通道已断开,需要重连
            if (WriteCallback !=null){
                WriteCallback.onFailed(WriteCallback.FAILED_BLUETOOTH_DISCONNECT);
            }

            // connect(address);
            return;
        }

        BluetoothGattService service = mBluetoothGatt.getService(UUID.fromString(uuid_service_s2));
        if (service == null) {
            if (WriteCallback !=null){
                // TODO: 2018/2/26 服务为空
                WriteCallback.onFailed(WriteCallback.FAILED_INVALID_SERVICE);
            }
            return;
        }
        BluetoothGattCharacteristic characteristic_witer = service.getCharacteristic(UUID.fromString(UUid.uuid_characteristisc_write));
        if (characteristic_witer == null && mWriteCallback != null) {
            // TODO: 2018/2/26 写特征为空
            WriteCallback.onFailed(WriteCallback.FAILED_INVALID_CHARACTER);

            return;
        }

        characteristic_witer.setValue(value);
        //发送
        boolean b = mBluetoothGatt.writeCharacteristic(characteristic_witer);

    }

    /**
     * 可以放到此处具体检测
     */
    private boolean checkedBlue(ScanCallbackImpl scanCallbackImpl) {
        if (!isSupportBlueTooth) {
            scanCallbackImpl.notSupportBlueTooth();
            return true;
        }
        if (!isSupportBle) {
            scanCallbackImpl.notSupportBleTooth();
            return true;
        }
        //提前再获取一次madapter--madapter有可能为null
//        if (mAdapter == null){
//            mAdapter = BluetoothAdapter.getDefaultAdapter();
//        }
        if (mAdapter == null || !mAdapter.isEnabled()) { //需要打开蓝牙
            scanCallbackImpl.openBlueTooth();
            return true;
        }
        return false;
    }

    public BluetoothAdapter getBlueToothAdapter() {
        if (mAdapter == null){ //为null的时候,再获取一次
            mAdapter = BluetoothAdapter.getDefaultAdapter();
        }
        return mAdapter;
    }



    //判断蓝牙是否可用
    public boolean isEnable() {
        if (mAdapter != null) {
            return mAdapter.isEnabled();
        }
        return false;
    }

    /**
     * 回调是在子线程中--是一个异步方法
     * BluetoothGatt--连接的通道
     * 每个远程设备连接成功,都会有一个BluetoothGatt
     * 多个设备的连接的回调可以用同一个
     */
    private class BleGattCallback extends BluetoothGattCallback {
        /**
         * 连接状态改变，只要连接了就会进入此方法-
         * 断开设备---一般是调用disconnect,然后在回调中调用close
         *
         * @param gatt     GATT
         * @param status   当前操作是否完成的状态值,指相应的连接或断开操作是否完成,不是指状态---
         *                 点了连接,这个操作完成了status=0,
         *                 若远程设备不存在,那么这个操作失完不成的,status不等于0(例如133)
         * @param newState 状态----用的是BluetoothProfile的状态
         *                 内部重连---最好能先扫描--(耗时长?)
         *                 信号弱断开----0,0
         *
         *    status:     建议不要使用status,最好的方法是自己定义一个状态来区分是失败还是断开
         *
         *                 因距离远而断开----5.0以上为8,5.0下为0---newstate还是0
         *
         *                 直接关掉终端------5.0上为8,5.0以下为0---newsate还是0
         *
         *                 频繁建立连接，导致连接占用的资源太多-------------133 /257
         *                 133表示许多连接-----------------------------133 /257---连接,断开次数多了后就会出现
         */
        @Override
        public void onConnectionStateChange(final BluetoothGatt gatt, final int status, final int newState) {
            LogUtils.i("ble", "status:" + status + ",newState:" + newState);


            if (newState == BluetoothGatt.STATE_CONNECTED) {//连接成功---蓝牙连接成功,建立了通道,但不可通信
                isActiveDisconnect = false;
                gatt.discoverServices();//连接成功后,获取设备上的服务--获取了服务,才可以进行通信
//            }else if (status == 133){ //也是连接失败---内部连接失败
            }
//            else if (status != 0 && retryCount < GATT_CONNECT_RETRY_MAX_COUNT){ //也是连接失败---内部连接失败--重连--18s后进入这里,下次一次就连上了
//                Log.i("abc","133重新连接");
//                reset();
//                //应当只进行3次--不应更多
//                retryCount++;
//                connect(pre_connectAddress);
//                //进行重连
//            }
            else if (newState == BluetoothGatt.STATE_DISCONNECTED){//连接断开
                //断开后重连逻辑----被动断开-->延迟一下,再打开扫描--->再连接--(扫描是一定要打开的,连接可让外部再连即可)
                reset();

                mHandler.removeCallbacksAndMessages(null);
                  if (connectState == ConnectState.CONNECT_PROCESS ){//连接失败---远程设备不存在
                      //连接失败--就没连接成功过-----可能被超时截胡--超时会取消回调
                      connectState = ConnectState.CONNECT_FAILURE;
                      runOnMainThread(new Runnable() {
                          @Override
                          public void run() {
                              /**
                               * 要想有重连操作---要不让外部调扫描
                               * 断开后,必须先执行一个延迟的扫描,再通知外部断开了
                               *
                               *断开连接，开始扫描。经测试，不能直接调用startSearch()--所以放到runnale中?,否则会有10s的延时---
                               *另外，若立即开始扫描的话，由于蓝牙节点的广播切换需要时间，可能还会扫描到"02"广播包,导致不必要的连接。----需要延迟后再扫描
                               *
                               * 特别注意,要是不执行延时扫描,直接回调出去---外部直接重连--会导致,连接途中成功--失败--成功--失败--成功,多次切换--倒是最后也会连接成功
                               */
                              //   mHandler.postDelayed(disRunnable, 400);
                              mIConnectCallback.onFaild(new ConnectionException(gatt,status));
                          }
                      });

                  }else if (connectState == ConnectState.CONNECT_SUCCESS){
                      //连接断开
                      connectState = ConnectState.CONNECT_DISCONNECT;
                      runOnMainThread(new Runnable() {
                          @Override
                          public void run() {
                              mHandler.removeCallbacksAndMessages(null);//
                              mIConnectCallback.onDisconnect(isActiveDisconnect);//断开连接

                          }
                      });
                  }
            }


        }

        /**
         * 发现服务，主要用来获取设备支持的服务列表---在此处进行重连
         *
         * @param gatt   GATT
         * @param status 当前状态
         */
        @Override
        public void onServicesDiscovered(final BluetoothGatt gatt, int status) {
//            Log.i("connects_state", "onServicesDiscovered:::status:" + status);
            mHandler.removeCallbacksAndMessages(null);//取消超时
            if (status == BluetoothGatt.GATT_SUCCESS) {//比较的是通道值,不是状态值了
                mBluetoothGatt = gatt;
                connectState = ConnectState.CONNECT_SUCCESS;//连接成功
                //连接成功,建立了通道---并在此通道上获取到了服务,可以进行通信了
                //此处,获取到Gatt服务了-----到这里才可以进行通信--上面只是连接成功,但没获取服务,特征等,是不能通信的
                BluetoothGattService service = mBluetoothGatt.getService(UUID.fromString(uuid_service_s2));
                if (service == null) {
                    reset();
                    connectState = ConnectState.CONNECT_FAILURE;
                    if (mIConnectCallback != null){
                        runOnMainThread(new Runnable() {
                            @Override
                            public void run() {
                                //建立通道失败
                                    mIConnectCallback.onFaild(new DeviceException(0));
                            }
                        });
                    }
                    return;
                }
                BluetoothGattCharacteristic characteristic = service.getCharacteristic(UUID.fromString(UUid.uuid_characteristisc_notify));
                if (characteristic == null && mIConnectCallback != null) {
                    reset();
                    connectState = ConnectState.CONNECT_FAILURE;
                    runOnMainThread(new Runnable() {
                        @Override
                        public void run() {
                            //建立通道失败
                            mIConnectCallback.onFaild(new DeviceException(1));
                        }
                    });
                    return;
                }
                //b,b1为false时,建立通道失败
                boolean b1 = mBluetoothGatt.setCharacteristicNotification(characteristic, true);//使能收到通知,一旦这个特征值有变化就通知我们
                    BluetoothGattDescriptor descriptor = characteristic.getDescriptor(UUID.fromString(UUid.uuid_descripe_s));
                    descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
                    boolean b = mBluetoothGatt.writeDescriptor(descriptor);
                    if (mIConnectCallback != null) {
                        isActiveDisconnect = false;
                    runOnMainThread(new Runnable() {
                        @Override
                        public void run() {
                            //修改连接方式为ble
                           // LansManager.setConnectMethod(LansManager.connect_ble);
                            //连接成功---再停止扫描
                            connectAddress = gatt.getDevice().getAddress();
                            DeviceOrders.device_data_status = DeviceOrders.flag_work;
                            mIConnectCallback.onSuccess(gatt.getDevice());
                            //获取初始化信息
                            send(DeviceOrders_2202.Orders.order_request_initinfo.getBytes(),null);

                            new Thread(() -> {
                                try {
                                    Thread.sleep(500);
                                    send(DeviceOrders_2202.Orders.order_request_initinfo.getBytes(),null);
                                } catch (InterruptedException e) {
                                    throw new RuntimeException(e);
                                }
                            }).start();
                        }
                    });
                }

            } else {//此处连接失败,则需要进行重连---没有发现服务设备
                reset();
                 connectState = ConnectState.CONNECT_FAILURE;
                 runOnMainThread(new Runnable() {
                     @Override
                     public void run() {
                         mIConnectCallback.onFaild(new ConnectionException(gatt, status));

                     }
                 });
            }

        }

        /**
         * 只给队列中的回调发送数据
         */
        @Override
        public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
            if (mReceviRequestQueue != null) {
                HashMap<String, ReceviCallback> map = mReceviRequestQueue.getMap();
                final byte[] value = characteristic.getValue();
                if (value == null){ return;}
                for (String key : map.keySet()) {
                    final ReceviCallback receviCallback = map.get(key);

                            receviCallback.onRecive(value);
//                    runOnMainThread(new Runnable() {
//                        @Override
//                        public void run() {
//
//                        }
//                    });
                }
            }
        }

        //发送数据的结果
        @Override
        public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            if (mWriteCallback != null) { //16进制哪里用了
                if (status == BluetoothGatt.GATT_SUCCESS && mWriteCallback != null) {
                    runOnMainThread(new Runnable() {
                        @Override
                        public void run() {
                            mWriteCallback.onSuccess();
                        }
                    });
                } else if (status == BluetoothGatt.GATT_FAILURE && mWriteCallback != null) {
                    runOnMainThread(new Runnable() {
                        @Override
                        public void run() {
                            mWriteCallback.onFailed(WriteCallback.FAILED_OPERATION);
                        }
                    });
                } else if (status == BluetoothGatt.GATT_WRITE_NOT_PERMITTED) {
                    // TODO: 2018/2/28 没有写的权限
                }
            }

        }



        @Override
        public void onReadRemoteRssi(BluetoothGatt gatt, final int rssi, int status) {
            //判断信号强度-80以内的,不变化就认为是断开了------只是针对硬关机
            //rssi_curr = rssi;
            if (mReceviRequestQueue != null) {
                HashMap<String, ReceviCallback> map = mReceviRequestQueue.getMap();
                for (String key : map.keySet()) {
                    final ReceviCallback receviCallback = map.get(key);
                    runOnMainThread(new Runnable() {
                        @Override
                        public void run() {
                            receviCallback.onRssi(rssi);
                        }
                    });
                }
            }

        }
    }

}



























