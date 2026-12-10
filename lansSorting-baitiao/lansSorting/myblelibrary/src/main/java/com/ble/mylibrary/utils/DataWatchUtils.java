package com.ble.mylibrary.utils;

import android.text.TextUtils;

import com.ble.mylibrary.core.DeviceOrders;
import com.ble.mylibrary.core.DeviceParameter;
import com.ble.mylibrary.interfaces.PeelMode;
import com.ble.mylibrary.outdevice.BleManager;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * author: lsg
 * date: On 2020/2/5
 * desc:数据需一直检测,数据分析
 */
public class DataWatchUtils {

    private static StringBuilder sb = new StringBuilder();
    static DecimalFormat df2 = new DecimalFormat("0.00");
    static DecimalFormat df1 = new DecimalFormat("0.0");
    static DecimalFormat df3 = new DecimalFormat("0.000");
    static DecimalFormat df4 = new DecimalFormat("0.0000");
    //获取重量值
    private static String mResult = "-1";
    static String rex_weight = "\\d{5}-?[a,n]W";
    static Pattern p_weight = Pattern.compile(rex_weight);

    /**
     * 获取称重值
     */
    public static String getWeight(String data, int num) {
        String curr_five_bit;
        float data_float;
        Matcher m = p_weight.matcher(data);
        if (m.find()) {
            curr_five_bit = m.group().substring(0, 5);
        } else {
            return mResult;
        }
        sb.append(curr_five_bit);
        sb.insert(5 - num, ".");
        //不需纠错
        data_float = Float.parseFloat(sb.toString());//float类型的数据
        switch (num) {
            case 0:
                //  int result_num = Integer.parseInt(curr_five_bit);
                mResult = curr_five_bit;
                break;
            case 1:
                mResult = df1.format(data_float);
                //   mResult = Double.parseDouble(df1.format(data_float));
                break;
            case 2:
                mResult = df2.format(data_float);

                // mResult = Double.parseDouble(df2.format(data_float));
                break;
            case 3:
                mResult = df3.format(data_float);

                //  mResult = Double.parseDouble(df3.format(data_float));
                break;
            case 4:
                mResult = df4.format(data_float);

                //  mResult = Double.parseDouble(df4.format(data_float));
                break;
        }
        sb.delete(0, sb.length());

        mResult = data.contains("-") ? "-" + mResult : mResult;
        // Log.i("abc","mResult::"+mResult);

        return mResult;
    }

    /**
     * 获取称电压
     */
    public static int index_arr = -1;
    private static String[] arr = new String[10];
    private static BigDecimal total_temp;
    private static String rex_voltage = "\\d{4}B";

    private static String rex_voltage_usb = "BT([\\d.]+)CT([\\d.]+)";

    private static Pattern pattern_voltage_usb = Pattern.compile(rex_voltage_usb);
    private static Pattern p = Pattern.compile(rex_voltage);
     //BT15.76CT15.80     08.51TC67.51TB

   // 67.31TB97.31TC
    public static void getVoltage_d_d(String data) {
        Matcher m = p.matcher(data);//4312B
        Matcher m_usb = pattern_voltage_usb.matcher(data);
        if (m.find()) {
            String voltages = m.group();
            String charstate = String.valueOf(voltages.charAt(3));
            if (charstate.endsWith("0") || charstate.endsWith("1") || charstate.endsWith("3")) {
                DeviceParameter.isCharge = true;
            } else {
                DeviceParameter.isCharge = false;
            }
            /*1.获取临时电压*/
            String voltage_temp = new StringBuilder().append(voltages.substring(0, 3)).insert(1, ".").toString();
            total_temp = new BigDecimal("0");
            //Log.i("abc","临时电压:"+voltage_temp);
            if (index_arr == -1) {
                for (int i = 0; i < 10; i++) {
                    arr[i] = voltage_temp;
                }
            } else {
                if (index_arr == arr.length - 1) {
                    index_arr = 0;
                }
                arr[index_arr] = voltage_temp;

            }
            index_arr++;
            /*2.求平均电压*/
            for (String item : arr) {
                total_temp = total_temp.add(new BigDecimal(item));
            }
            BigDecimal avg = total_temp.divide(new BigDecimal(arr.length + ""), 2, BigDecimal.ROUND_DOWN);
            // Log.i("abc","平均电压:"+avg);
            /*3.计算百分比*/
            DeviceParameter.voltage_percent = ((avg.subtract(new BigDecimal("3.6"))).divide(new BigDecimal("0.6"), 1, BigDecimal.ROUND_DOWN)).multiply(new BigDecimal("100")).setScale(0, BigDecimal.ROUND_UP).toPlainString();
            // Log.i("abc","百分比:"+ TempConstant.voltage_percent);
            DeviceParameter.voltage = Double.parseDouble(new StringBuilder().append(voltages.substring(0, 3)).insert(1, ".").toString());
        }else  if (m_usb.find()){
            String voltage = m_usb.group(1);
            if (!TextUtils.isEmpty(voltage)){
                //电压
               DeviceParameter.voltage = new BigDecimal(voltage).setScale(1,RoundingMode.HALF_UP).doubleValue();

                //百分比  13v---0%； 16.7---100%       (100 -0) /(16.7-13) = (x -0)/(电压-13）
//               double aa =  100*(DeviceParameter.voltage - 13)/3.7;
                DeviceParameter.voltage_percent = new BigDecimal("100").multiply(new BigDecimal(DeviceParameter.voltage + "").subtract(new BigDecimal("13"))).divide(new BigDecimal("3.7"),RoundingMode.HALF_UP).toPlainString();
               //是否充电----第二个电压大于17v就是充电
                String voltage2 = m_usb.group(2);
                if (!TextUtils.isEmpty(voltage2) && Double.parseDouble(voltage2) > 17){
                    DeviceParameter.isCharge = true;
                }else{
                    DeviceParameter.isCharge = false;
                }


            }

        }
    }

    /**
     * 获取状态值
     */
    //  static DeviceStatus deviceStatus = DeviceStatus.STATE_DEVICE__UNKNOWN;
    public static void setStatus(String data) {

        /**
         * 心跳,待机中
         */
//         if (data.contains(DeviceOrders.orders_s_status_wait)) {
//            deviceStatus = DeviceStatus.STATE_DEVICE__STDBY;
//        }
        /**
         *过载
         */
        //   else
        if (data.contains(DeviceOrders.orders_s_status_overload)) {
            DeviceOrders.device_data_status = DeviceOrders.flag_overloading;
            DeviceOrders.device_data_isError = true;
        }

        /**
         * 负重
         */
        else if (data.contains(DeviceOrders.orders_s_status_bearload)) {
            DeviceOrders.device_data_status = DeviceOrders.flag_bearload;
            DeviceOrders.device_data_isError = true;

        }
        /**
         * 外卖
         */
        else if (data.contains(DeviceOrders.orders_s_takeaway)) {
            DeviceOrders.device_data_status = DeviceOrders.flag_takeaway;
            DeviceOrders.device_data_isError = false;

        }
        /**
         * 工作
         */
        else if (data.contains(DeviceOrders.orders_s_status_work1) || data.contains(DeviceOrders.orders_s_status_work2)) {
            //  deviceStatus = DeviceStatus.STATE_DEVICE_DEFAULT;
            DeviceOrders.device_data_status = DeviceOrders.flag_work;
            DeviceOrders.device_data_isError = false;
        }
        //  return DeviceOrders.device_flag;
    }

    /**
     * 检测是否稳定
     */
    private static boolean isStable = false;

    public static boolean isStable(String data) {
        if (data.contains(DeviceOrders.order_s_stable)) { //检测是否稳定
            isStable = true;
        } else if (data.contains(DeviceOrders.order_s_no_stable)) {
            isStable = false;
        }
        return isStable;
    }

    /**
     * 零点指示灯
     */
    private static boolean isZeroLight = false;

    public static boolean isZeroLight(String data) {
        if (data.contains(DeviceOrders.order_s_zerolight)) {
            isZeroLight = true;
        } else if (data.contains(DeviceOrders.order_s_no_zerolight)) {
            isZeroLight = false;
        }
        return isZeroLight;
    }

    /**
     * 去皮指示灯
     */
    private static boolean isPeelLight = false;

    public static boolean isPeelLight(String data) {
        if (data.contains(DeviceOrders.order_s_peellight)) {
            isPeelLight = true;
        } else if (data.contains(DeviceOrders.order_s_no_peellight)) {
            isPeelLight = false;
        }
        return isPeelLight;
    }

    /**
     * 获取皮重
     */
    static float peel_data;//当前的去皮值
    static String rex_peel = "(\\d{5})P";
    static String rex_peel_d = "(\\d{5})D";
    static Pattern p_ppel = Pattern.compile(rex_peel);
    static Pattern p_ppel_d = Pattern.compile(rex_peel_d);
    private static StringBuilder sb_peel = new StringBuilder();
    private static PeelMode peelMode;

    public static PeelMode getPeel(String data) {
        if (!isPeelLight) {
            peelMode = null;
        }
        String curr_five_peel = "";//去皮值的五位
        Matcher m = p_ppel.matcher(data);
        Matcher m_d = p_ppel_d.matcher(data);
        if (m.find()) {
            curr_five_peel = m.group(1);
            syncPeelData(curr_five_peel);
            peelMode = PeelMode.WeightPell;
        } else if (m_d.find()) {
            curr_five_peel = m_d.group(1);
            syncPeelData(curr_five_peel);
            peelMode = PeelMode.DigitPell;
        }
        if (peelMode != null) {
            peelMode.setData(peel_data);
        }
        return peelMode;
    }

    private static void syncPeelData(String curr_five_peel) {
        float data_peel_float;
        sb_peel.append(curr_five_peel);
        sb_peel.insert(5 - DeviceParameter.POINT_NUM, ".");//两位小数
        data_peel_float = Float.parseFloat(sb_peel.toString());//float类型的数据
        //peel_data = Float.parseFloat(df2.format(data_peel_float));
        peel_data = Float.parseFloat(data_peel_float + "");
        sb_peel.delete(0, sb_peel.length());
    }

    /**
     * 设置电子皮
     */
    public static void set_zpData(String order_pre, String zs, String xs) {
        //String zs = zhipi_data;
        //String xs = "";
        //if (zhipi_data.contains(".")) {
        //    int i = zhipi_data.indexOf(".");
        //    zs = zhipi_data.substring(0, i);
        //    xs = zhipi_data.substring(i + 1);
        //}
        //if (xs.length() > DeviceParameter.POINT_NUM){
        //    System.out.println("错误");
        //
        //}
        //if (zhipi_data.length() >= 7){
        //    System.out.println("错误");
        //}
        //添加0
        int add_0 = DeviceParameter.POINT_NUM - xs.length();
        if (add_0 > 0) {
            for (int i = 0; i < add_0; i++) {
                xs = xs + "0";
            }
        }
        String order = zs + xs;
        int add_pre_0 = 5 - order.length();
        if (add_pre_0 > 0) {
            for (int i = 0; i < add_pre_0; i++) {
                order = "0" + order;
            }
        }
        String order_zhipi = String.format(order_pre, order);
        //String order_zhipi = "";
        //if (zhipi_data.contains(".")) {
        //    int i = zhipi_data.indexOf(".");
        //    String zhipi_1 = zhipi_data.substring(0, i);
        //    String zhipi_2 = zhipi_data.substring(i + 1);
        //    order_zhipi = getZhipiOrder(order_pre,zhipi_1, zhipi_2);
        //} else {
        //    int length = zhipi_data.length();
        //    if (length == 1) {
        //      //  order_zhipi = "B00" + zhipi_data + "00p";
        //        order_zhipi = String.format(order_pre,"00"+zhipi_data+"00");
        //    } else if (length == 2) {
        //       // order_zhipi = "B0" + zhipi_data + "00p";
        //        order_zhipi =  String.format(order_pre,"0"+zhipi_data+"00");
        //    } else if (length == 3) {
        //       // order_zhipi = "B" + zhipi_data + "00p";
        //        order_zhipi = String.format(order_pre,zhipi_data+"00");
        //    }
        //}
        BleManager.send(order_zhipi.getBytes(), null);

    }

    private static String getZhipiOrder(String orderpre, String zhipi_1, String zhipi_2) {
        String order1 = "";
        String order2 = "";
        if (zhipi_1.length() == 1) {
            order1 = "00" + zhipi_1;
        } else if (zhipi_1.length() == 2) {
            order1 = "0" + zhipi_1;
        } else if (zhipi_1.length() == 3) {
            order1 = zhipi_1;
        }
        if (zhipi_2.length() == 1) {
            order2 = zhipi_2 + "0";
        } else if (zhipi_2.length() == 2) {
            order2 = zhipi_2;
        }
        //   return "B" + order1 + order2 + "p";
        return String.format(orderpre, order1 + order2);
    }

    //数据反转
    public static String getStringFromByte(byte[] bytes) {
        StringBuffer sb = new StringBuffer().append(new String(bytes));
        String data = sb.reverse().toString();
        return data;
    }

}
