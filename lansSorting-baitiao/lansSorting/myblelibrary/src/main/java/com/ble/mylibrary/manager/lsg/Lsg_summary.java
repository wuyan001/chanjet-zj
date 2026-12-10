package com.ble.mylibrary.manager.lsg;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanSettings;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.ParcelUuid;
import android.util.Log;

import com.ble.mylibrary.common.UUid;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * author: lsg
 * date: On 2020/2/12
 * desc:一个ble终端包含多个service,一个service包含多个characteristic,
 *      一个characteristic包含一个value和多个descriptor,一个descriptor包含一个value
 * 1.设备中有用的服务一个,特征2个(通知,写),描述符一个(描述符是通知特征下的---从写特征获取的描述符是空的)
 * 2.uuid:服务,读,写,通知,描述符----共5个uuid
 * 3.characteristic(BluetoothGattCharacteristic)----可以分为读,写,通知,指示----4种通道---每种通道对应自己的属性,权限和功能
 *
 * 4.要想触发onCharacteristicRead方法,那么就需要 boolean b = mBluetoothGatt.readCharacteristic(characteristic);
 *   同时这个方法中的characteristic必须是读通道才可以触发回调方法---否则,上面的b是false
 *
 * 5.BluetoothGattDescriptor
 * a.获取---在characteristic_notify中才可以获取到,在characteristic_witer中获取到的是null
 *   descriptor= characteristic_notify.getDescriptor(UUID.fromString(UUid.uuid_descripe_s));//正确
 *   descriptor= characteristic_witer.getDescriptor(UUID.fromString(UUid.uuid_descripe_s));//错误
 * a.触发回调---只要执行
 *   bluetoothGatt.writeDescriptor(bluetoothGattDescriptor)
 *   bluetoothGatt.readDescriptor(bluetoothGattDescriptor)
 *   就会触发onDescriptorWrite和onDescriptorRead方法(不需要对应是否有这个属性--都有这个属性)
 *b.设置是否可通知
 *  bluetoothGattDescriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
 *  bluetoothGattDescriptor.setValue(BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE);
 *
 * 5.characteristic属性有:读,写,通知,指示----当看到一个characteristic时,他本身所具有的属性就已经固定了
 * a.属性有:
 *    BluetoothGattCharacteristic.PROPERTY_READ
 *    BluetoothGattCharacteristic.PROPERTY_WRITE
 *    BluetoothGattCharacteristic.PROPERTY_NOTIFY
 *    BluetoothGattCharacteristic.PROPERTY_INDICATE
 * b.获取属性
 *   int charaProp = characteristic.getProperties();---和上面的属性值相等
 * c.判断当前characteristic具有什么属性
 *   charaProp & BluetoothGattCharacteristic.PROPERTY_WRITE) > 0----具有写的属性------具有了这个属性,那么两者的值就相等---相等取与的话,肯定大于0
 *   charaProp & BluetoothGattCharacteristic.PROPERTY_NOTIFY) > 0----具有通知的属性
 *
 *
 * 6.通知
 *  boolean b1 = mBluetoothGatt.setCharacteristicNotification(characteristic, enable);
 *  boolean b2 = descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
 *              descriptor.setValue(BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE);
 *
 * 7.写入(没有也可以--类型)
 *   characteristic_witer.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT);写入数据后,需要周边设备给出响应才会回调onCharacteristicWrite
 *   characteristic_witer.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE);写入数据后,不需要周边设备给出响应就可以回调onCharacteristicWrite
 *   characteristic_witer.setValue("xxx");
 *   mBluetoothGatt.writeCharacteristic(characteristic_witer);
 *
 */
public class Lsg_summary {
    private BluetoothGatt mBluetoothGatt;

    public void init(Context context) {
          //1.一个手机只有一个BluetoothAdapter
          BluetoothManager bluetoothManager = (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
          BluetoothAdapter adapter = bluetoothManager.getAdapter();

          BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
            //manager=null;表示手机就没有支持蓝牙的硬件
            //如果adapter = null;表示没有蓝牙驱动



          //2.蓝牙是否可用
          boolean enabled = adapter.isEnabled();

          //3.ble是否可用
          boolean b = context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE);

          //4.打开蓝牙
          boolean enable = adapter.enable();

          Intent intent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
          context.startActivity(intent);

          //5.扫描
          adapter.getBluetoothLeScanner().startScan(null);

          ScanSettings settings = new ScanSettings
                  .Builder()
                  //例如这里设置的低延迟模式，也就是更快的扫描到周围设备，相应耗电也更厉害
                  .setScanMode(ScanSettings.SCAN_MODE_LOW_POWER)
                  .build();
          List<ScanFilter> scanFilters = new ArrayList<>();
          ScanFilter scanFilter = new ScanFilter
                  .Builder()
                  .setDeviceAddress("xxx")
                  .setDeviceName("xxxx")
                  //ble中心设备开启扫描，设置所关心的serviceuuid
                  .setServiceUuid(ParcelUuid.fromString(UUid.uuid_service_s))
                  .build();
          scanFilters.add(scanFilter);
          //adapter.getBluetoothLeScanner().startScan(scanFilters,settings,null);
          //adapter.getBluetoothLeScanner().stopScan(null);

          //6.连接
          String address = "";
          BluetoothDevice remoteDevice = adapter.getRemoteDevice(address);
          BluetoothGatt bluetoothGatt = remoteDevice.connectGatt(context, false, null);//false是立即连接;true连接速度慢

          //7.读取----true和enable都是开着,才可以收到通知(有一者不行那就收不到通知了)
        BluetoothGattService service = mBluetoothGatt.getService(UUID.fromString(UUid.uuid_service_s));
        BluetoothGattCharacteristic characteristic = service.getCharacteristic(UUID.fromString(UUid.uuid_characteristisc_notify));
        boolean b1 = mBluetoothGatt.setCharacteristicNotification(characteristic, true);

        BluetoothGattDescriptor descriptor = characteristic.getDescriptor(UUID.fromString(UUid.uuid_descripe_s));
        descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
        //descriptor.setValue(BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE);

        boolean bb = mBluetoothGatt.writeDescriptor(descriptor);


        //8.发送(类型不写也可以)
        BluetoothGattCharacteristic characteristic_witer = service.getCharacteristic(UUID.fromString(UUid.uuid_characteristisc_notify));
          //1.写入数据后,需要周边设备给出响应才会回调onCharacteristicWrite
        characteristic_witer.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT);
          //写入数据后,不需要周边设备给出响应就可以回调onCharacteristicWrite
        // characteristic_witer.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE);
        //2.写入数据时,使得onCharacteristicChanged可以收到回调
       // BluetoothGattDescriptor descriptor2 = characteristic_witer.getDescriptor(UUID.fromString(UUid.uuid_descripe_s));
        //descriptor2.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
       // boolean bbb = mBluetoothGatt.writeDescriptor(descriptor2);
        characteristic_witer.setValue("xxx");
       mBluetoothGatt.writeCharacteristic(characteristic_witer);
    }

    /**
     * 断开Gatt连接
     */
    public synchronized void disconnectGatt(String mac) {
        BluetoothGatt gatt = null;
        if (gatt != null) {
            gatt.disconnect();
        }
        if (gatt != null) {
            clearCacheDevice(gatt);
        }
        if (gatt != null) {
            gatt.close();
        }

}
    /**
     * 清除Gatt缓存
     */
    private void clearCacheDevice(BluetoothGatt bluetoothGatt) {
        try {
            Method method = BluetoothGatt.class.getMethod("refresh");
            method.invoke(bluetoothGatt);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 在项目中如果有多个ble或 ble + 经典蓝牙连接，在一些临界情况（比如设备重启，crash闪退重启），
     * a ble连接可能需要移除b ble（或 b经典蓝牙）连接产生的设备，否则会导致a ble一直连接不上。
     */
    private void removeBond(){
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        BluetoothDevice remoteDevice = defaultAdapter.getRemoteDevice("另一个ble 或者 蓝牙设备mac值");
        if (remoteDevice.getBondState() == BluetoothDevice.BOND_BONDED) {
            try {
                Method removeBond = remoteDevice.getClass().getDeclaredMethod("removeBond");
                removeBond.invoke(remoteDevice);
                Log.d("abc" , "成功移除系统bug");
            } catch (Exception e) {
                Log.e("abc" , "反射异常");
            }
        }
    }
}
