package com.ble.mylibrary.manager.lsg;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.content.Context;
import android.util.Log;

import com.ble.mylibrary.common.UUid;
import com.ble.mylibrary.exception.ConnectionException;
import com.ble.mylibrary.interfaces.ConnectCallback;
import com.ble.mylibrary.interfaces.WriteCallback;
import com.ble.mylibrary.utils.UiUtils;

import java.util.UUID;

import static com.ble.mylibrary.common.UUid.uuid_service_s;

/**
 * author: lsg
 * date: On 2020/2/11
 * 1.BluetoothGattCallback:设备给返回的回调接口
 * 2.BluetoothGatt继承BluetoothProfile
 * 3.此类对应有9个方法---要触发回调,都是传递了一个对象过去的---都是被动的方法--有其他地方主动触发了回调,这9个方法才可以被触发
 *    1.onCharacteristicChanged
 *    2.onCharacteristicRead
 *    3.onCharacteristicWrite
 *    4.onConnectionStateChange
 *    5.onDescriptorRead
 *    6.onDescriptorWrite
 *    7.onReadRemoteRssi
 *    8.onReliableWriteCompleted
 *    9.onServicesDiscovered
 * 4.蓝牙芯片分为单模和双模
 *    单模：只能执行低功耗协议栈，也就是只支持ble。
 *    双模：支持传统蓝牙以及ble的使用。
 */
public class LsgGattCallback extends BluetoothGattCallback {
    private  final String TAG = "ble";
    private BluetoothGatt mBluetoothGatt;
    private ConnectCallback mIConnectCallback;
    private WriteCallback mWriteCallback;
    private String connectAddress;

    /**
     *  1.连接状态的回调
     * bluetoothDevice.connectGatt(this, false, mGattCallback);的回调--触发的回调
     *
     */
    @Override
    public void onConnectionStateChange(final BluetoothGatt gatt, final int status, final int newState) {
        //gatt:GATT客户端
        //status:此次操作的状态码，返回0时代表操作成功，返回其他值就是各种异常
        //newState:当前连接处于的状态，例如连接成功，断开连接等
        //当连接状态改变时触发此回调

        /**
         * status:操作成功---------表示客户端发送了连接的请求------发送给服务端了,发送出去了---至于服务端对于这个连接请求有没有收到或者怎么处理,是不管的
         * newstatus:状态改变-----客户端的连接状态改变了
         */


        //public final class BluetoothGatt implements BluetoothProfile
         if (status == BluetoothGatt.GATT_SUCCESS) { //表示连接的请求发送出去了---操作成功了
            // BluetoothGatt.STATE_CONNECTED = BluetoothProfile.STATE_CONNECTED = 2
            if (newState == BluetoothGatt.STATE_CONNECTED) { //表示建立了连接-----等于2
                /**
                 * 使得可以回调onServicesDiscovered方法
                 */
                gatt.discoverServices();
                //BluetoothGatt.STATE_DISCONNECTED = BluetoothProfile.STATE_DISCONNECTED = 0
            } else if (newState == BluetoothGatt.STATE_DISCONNECTED) { //等于0表示断开
                reset();

            }
        }else{
            Log.e("abc","操作失败");
        }
    }


    /**
    * 2.发现服务，主要用来获取设备支持的服务列表---在此处进行重连
     * gatt.discoverServices();的回调---触发的回调
     */
    @Override
    public void onServicesDiscovered(final BluetoothGatt gatt, int status) {
        //gatt:GATT客户端
        //status:此次操作的状态码，返回0时代表操作成功，返回其他值就是各种异常

        if (status == BluetoothGatt.GATT_SUCCESS) {//比较的是通道值,不是状态值了
            mBluetoothGatt = gatt;

            BluetoothGattService service = mBluetoothGatt.getService(UUID.fromString(UUid.uuid_service_s));
            BluetoothGattCharacteristic characteristic_write = service.getCharacteristic(UUID.fromString(UUid.uuid_characteristisc_notify));
            //通过uuid获取到此服务下的通知特征
            BluetoothGattCharacteristic characteristic_notify = service.getCharacteristic(UUID.fromString(UUid.uuid_characteristisc_notify));
            /**
             *使得可以回调onCharacteristicChanged
             * 因为可设true/false,所以onCharacteristicChanged方法中是否可收到数据,是可控
             */
            boolean b1 = mBluetoothGatt.setCharacteristicNotification(characteristic_notify, true);
//            /**
//             * 使得可以回调onCharacteristicRead
//             */
//            mBluetoothGatt.readCharacteristic(characteristic_notify);

            //描述符可不用的
            //Descriptor:对Characteristic的描述，例如范围、计量单位等。
            BluetoothGattDescriptor descriptor = characteristic_notify.getDescriptor(UUID.fromString(UUid.uuid_descripe_s));


            boolean b2 = descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
           // boolean b2 = descriptor.setValue(BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE); //关闭通知
            /**
             * 使得可以回调onDescriptorWrite
             */
            boolean b = mBluetoothGatt.writeDescriptor(descriptor);



            Log.d(TAG, "onDescriptorWrite: " + "进行设置");
            connectAddress = gatt.getDevice().getAddress();

        } else {//此处连接失败,则需要进行重连---没有发现服务设备
            reset();
            mIConnectCallback.onFaild(new ConnectionException(gatt, status));
        }

    }

    /**
     * 3.接收到数据了
     * gatt.setCharacteristicNotification(characteristic, true);的回调---触发的回调
     * 上面方法参数可设true/false,所以此方法中是否可收到数据,是可控的
     */
    @Override
    public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        //gatt:GATT客户端
        //status:此次操作的状态码，返回0时代表操作成功，返回其他值就是各种异常
        //characteristic：特征值改变的特征
         byte[] value = characteristic.getValue();
        /**
         * 使得可以回调onCharacteristicRead
         */
        gatt.readCharacteristic(characteristic);
        Log.d(TAG, "onCharacteristicRead: " + "进行设置");

    }

    /**
     * 4.接收到数据了---同时可以读取发送成功后的数据
     * gatt.readCharacteristic(characteristic);的回调----触发的回调
     * 上面方法参数固定---调用了上面方法,那么此方法不可关
     * 使用:
     * 调用读取READ通道后返回的数据回调
     * 比如说 在onCharacteristicWrite里面调用 gatt.readCharacteristic(readCharact);之后 会回调该方法
     */
    @Override
    public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
        super.onCharacteristicRead(gatt, characteristic, status);
        //gatt:GATT客户端
        //status:此次操作的状态码，返回0时代表操作成功，返回其他值就是各种异常
        //characteristic:被读的特征
        Log.d(TAG, "onCharacteristicRead: " + "设置成功");
        if (status == BluetoothGatt.GATT_SUCCESS) { // 接收数据成功时

        }
    }

    /**
     *  5.发送数据的回调-----发送数据的结果
     *  gatt.wirteCharacteristic(mCurrentcharacteristic);的回调---触发的回调
     */
    @Override
    public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
       //gatt:GATT客户端
        //status:此次操作的状态码，返回0时代表操作成功，返回其他值就是各种异常
        //characteristic:被写的特征
        if (status == BluetoothGatt.GATT_SUCCESS && mWriteCallback != null  ) {
                UiUtils.runOnMainThread(new Runnable() {
                    @Override
                    public void run() {
                        mWriteCallback.onSuccess();
                    }
                });
            } else if (status == BluetoothGatt.GATT_FAILURE && mWriteCallback != null) {
                UiUtils.runOnMainThread(new Runnable() {
                    @Override
                    public void run() {
                        mWriteCallback.onFailed(WriteCallback.FAILED_OPERATION);
                    }
                });
            } else if (status == BluetoothGatt.GATT_WRITE_NOT_PERMITTED) {
                // TODO: 2018/2/28 没有写的权限
            }


    }

    /**
     * 6.获取设备的信号强度
     * gatt.readRemoteRssi();的回调---触发的回调
     */
    @Override
    public void onReadRemoteRssi(BluetoothGatt gatt, final int rssi, int status) {
        //判断信号强度-80以内的,不变化就认为是断开了------只是针对硬关机
        //rssi_curr = rssi;

    }

    /***********************************************************************************************/
    /**
     * 7.
     *gatt.executeReliableWrite();的回调--触发的回调
     */
    @Override
    public void onReliableWriteCompleted(BluetoothGatt gatt, int status) {
        super.onReliableWriteCompleted(gatt, status);
    }
    /**
     * 8.
     * gatt.readDescriptor(descriptor);的回调----触发的回调
     */
    @Override
    public void onDescriptorRead(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
        super.onDescriptorRead(gatt, descriptor, status);
        //gatt:GATT客户端
        //status:此次操作的状态码，返回0时代表操作成功，返回其他值就是各种异常
        //descriptor:被读的descriptor

        //当对descriptor的读操作完成时触发
    }

    /**
     * 9.
     * gatt.writeDescriptor(descriptor);的回调--触发的回调
     */
    @Override
    public void onDescriptorWrite(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
        super.onDescriptorWrite(gatt, descriptor, status);
       //gatt:GATT客户端
        //status:此次操作的状态码，返回0时代表操作成功，返回其他值就是各种异常
        //descriptor:被写的descriptor

        //当对descriptor的写操作完成时触发，“打开通知”一节会介绍
        Log.d(TAG, "onDescriptorWrite: " + "设置成功");
    }

    /**
     *10.
     * 当传输最大数据包大小发生变化时
     */
    @Override
    public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
        super.onMtuChanged(gatt, mtu, status);
        if (status == BluetoothGatt.GATT_SUCCESS) { // 修改最大传输数据包值成功

        }
    }

    /**
     * 发送数据
     */
    public void send(byte[] value){
        BluetoothGattService service = mBluetoothGatt.getService(UUID.fromString(uuid_service_s));
        BluetoothGattCharacteristic characteristic_witer = service.getCharacteristic(UUID.fromString(UUid.uuid_characteristisc_write));
        characteristic_witer.setValue(value);
        //以前没有
        //characteristic_witer.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE);
        //characteristic_witer.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT);

        /**
         *使得onCharacteristicWrite可以回调
         */
        boolean b = mBluetoothGatt.writeCharacteristic(characteristic_witer);

    }
    /**
     * 连接
     * // 第二个参数： 如果为false，则直接立即连接。
     * // 如果为true，则等待远程设备可用时（在范围内，。。）连接。并不是断开后重新连接。
     */
    public void connect(Context context,BluetoothDevice device){
        mBluetoothGatt = device.connectGatt(context, false, this);

    }
    /**
     * 获取信号强度---调用一次返回一次
     */
    public void getRssi(){
        /**
         * 使得可以触发onReadRemoteRssi
         */
        mBluetoothGatt.readRemoteRssi();
    }
    /**
     * 内部连接失败,断开
     */
    public synchronized void reset() {
        if (mBluetoothGatt != null) {
            mBluetoothGatt.close();
            mBluetoothGatt = null;
        }
        connectAddress = "";

    }
}
