package com.lans.sorting.utils

import android.app.Activity
import android.hardware.usb.UsbDevice
import android.util.Log
import com.alibaba.fastjson.JSON
import com.ble.mylibrary.utils.UiUtils
import com.gainscha.sdk2.ConnectType
import com.gainscha.sdk2.Printer
import com.gainscha.sdk2.PrinterFinder
import com.gainscha.sdk2.command.Tspl
import com.gainscha.sdk2.model.UsbPrinterDevice
import com.hztytech.printer.sdk.KmPrinter.KmPrinter
import com.hztytech.printer.sdk.km_usb.KmUsb
import com.hztytech.printer.sdk.km_usb.KmUsbAdapter
import com.lans.sorting.bean.OrderItemSaleBean
import com.lans.sorting.bean.OrderSaleBean
import com.lans.sorting.config.KEY_PRINTLABEL_JSON
import com.lans.sorting.config.isConnected_printer
import com.lans.sorting.config.settingvalue_printer_model
import com.lans.sorting.dto.JiaboPrinterConnectListener
import com.lans.sorting.dto.LayoutInfo
import com.szsicod.print.escpos.PrinterAPI
import com.szsicod.print.io.USBAPI
import java.io.IOException
import java.util.Locale

object PrinterUtils {


    fun initPrinter(
        activity: Activity,
        connectCallback: (() -> Unit)? = null,
        failCallback: ((String) -> Unit)? = null
    ) {
        when (settingvalue_printer_model) {
            0 -> {}
            1 -> connectKuaiMai(activity, connectCallback, failCallback) //快麦
            2 -> connectJiaBo(activity, connectCallback, failCallback) //佳博--usb
            3 -> connectPaiDa(activity, connectCallback, failCallback)//湃达
        }
    }

    private fun connectJiaBo(
        activity: Activity,
        connectCallback: (() -> Unit)?,
        failCallback: ((String) -> Unit)?
    ) {

        if (isConnected_printer) {
            connectCallback?.let {
                connectCallback()
            }
            return
        }
        //监听
        Printer.removeAllConnectionListener()
        Printer.addConnectionListener(JiaboPrinterConnectListener(connectCallback, failCallback))

        //判断是否有已连接
        val finder = PrinterFinder()
        finder.searchPrinters(ConnectType.USB_DEVICE, object :
            PrinterFinder.SimpleSearchPrinterResultListener() {
            override fun onSearchUsbPrinter(p0: UsbPrinterDevice?) {
                super.onSearchUsbPrinter(p0)
                val productName = p0?.usbDevice?.productName
//                if (productName.equals("USB Printer") || productName.equals("Gprinter USB Printer")){
                if (productName!!.contains("USB Printer")) {
                    //先断开--
                    Printer.connect(p0!!)
                    finder.stopSearchDevice()
                }
            }
        })

    }

    private fun connectPaiDa(
        activity: Activity,
        connectCallback: (() -> Unit)? = null,
        failCallback: ((String) -> Unit)? = null
    ) {

        val runnable = Runnable {
            run {
                val mPrinter = PrinterAPI.getInstance()
                if (mPrinter.isConnect) {
                    mPrinter.disconnect()
                }
                val io = USBAPI(activity)
                val ret = mPrinter.connect(io)
                when (ret) {
                    PrinterAPI.SUCCESS -> {
                        isConnected_printer = true
                        connectCallback?.let {
                            UiUtils.runOnMainThread {
                                connectCallback()
                            }
                        }
                    }

                    PrinterAPI.FAIL, PrinterAPI.ERR_PARAM -> {
                        isConnected_printer = false
                        failCallback?.let {
                            UiUtils.runOnMainThread {
                                failCallback.invoke("湃达打印机连接失败!")
                            }
                        }
                    }

                    -6 -> {
                        isConnected_printer = false
                        failCallback?.let {
                            UiUtils.runOnMainThread {
                                failCallback.invoke("未连接打印机")
                            }
                        }
                    }
                }
            }
        }
        Thread(runnable).start()

    }

    private fun connectKuaiMai(
        activity: Activity,
        connectCallback: (() -> Unit)? = null,
        failCallback: ((String) -> Unit)? = null
    ) {
        KmUsb.getInstance().openUsb(activity)
        KmUsb.getInstance().starUsbDevicesDiscovery()
        val usbDevices = KmUsb.getInstance().usbDevices

        if (usbDevices.size > 0) {
            var usbPrinter: UsbDevice? = usbDevices.firstOrNull { it.productName.equals("KM-118M") }
            if (usbPrinter == null) {
                //再依据pid与vid进行过滤
//                val usbPrinter2:UsbDevice? = usbDevices.firstOrNull {it.productId == 34816 && it.vendorId == 4070 }
                //vid:为4070---就可以----pid不确定
                usbPrinter = usbDevices.firstOrNull { it.vendorId == 4070 }
                if (usbPrinter == null) {
                    isConnected_printer = false
                    failCallback?.let {
                        failCallback.invoke("未找到快麦打印机")
                    }
                    return
                }
            }

            KmUsb.getInstance().usbConnect(usbPrinter, object : KmUsbAdapter() {
                override fun connectSuccess() {
                    super.connectSuccess()
                    isConnected_printer = true
                    connectCallback?.let {
                        connectCallback()
                    }
                }
            }, activity)
        } else {
            isConnected_printer = false
            failCallback?.let {
                failCallback.invoke("未找到usb设备")
            }
        }

    }

    fun printContent(
        orderItemSaleBean: OrderItemSaleBean,
        orderSaleBean: OrderSaleBean,
        succCallback: (() -> Unit)? = null,
        failCallback: ((String) -> Unit)? = null
    ) {
        when (settingvalue_printer_model) {
            0 -> {}
//            1-> printContent_kuaimai(orderItemSaleBean,succCallback,failCallback)
            1 -> printContent_kuaimai2(orderItemSaleBean, orderSaleBean, succCallback, failCallback)
            2 -> printContent_jiabo(orderItemSaleBean, orderSaleBean, succCallback, failCallback)
            3 -> printContent_paida(orderItemSaleBean, orderSaleBean, succCallback, failCallback)
        }
    }

    private fun printContent_jiabo(
        orderItemSaleBean: OrderItemSaleBean,
        orderSaleBean: OrderSaleBean,
        succCallback: (() -> Unit)?,
        failCallback: ((String) -> Unit)?
    ) {
        var label_json = PrefUtils.getInstance().getString(KEY_PRINTLABEL_JSON, "")
        if (label_json.isNullOrBlank() || label_json.length < 10) {
            return
        }
        val gson = com.google.gson.Gson()
        val layoutInfo = gson.fromJson(label_json, LayoutInfo::class.java)

        var bitmap =
            BitMapUtils.renderLayoutToBitmap(layoutInfo, orderSaleBean, orderItemSaleBean)
        if (bitmap != null) {
            if (Printer.getConnectedPrinters().isEmpty()) {
                failCallback?.let {
                    failCallback.invoke("请先连接打印机!")
                }
            }

            val printer = Printer.getConnectedPrinters()[0]


//           printer.setPrinterReadDataListener { printer, bytes ->
//               Log.i("456","收到数据::"+bytes?.toString()?.length)
//           }


            val cmd = Tspl()
            //标签大小（毫米，每毫米8个像素）
//            cmd.addSize(bitmap.getWidth() / 8, bitmap.getHeight() / 8)
            cmd.addSize(layoutInfo.labelWidth, layoutInfo.labelHeight)
            //标签间隙
            cmd.addGap(2)
            //速度
            cmd.addSpeed(4)
            //浓度
            cmd.addDensity(6)
            //偏移
            cmd.addReference(0, 0)
            //方向
            cmd.addDirection(false, false)
            //切刀
            cmd.addCutter(false)
            //撕离
            cmd.addTear(true)
            //剥离
            cmd.addPeel(false)
            //清除缓冲区
            cmd.addCls()
            //添加图片
            cmd.addBitmap(0, 0, bitmap, bitmap.getWidth(), Tspl.BITMAP_MODE.OVERWRITE, false)
            //打印份数
            cmd.addPrint(1)

            //打印
            val data = cmd.bytes
            Log.i("456", "data::" + String(data))
            try {
                printer.print(data, null)
                succCallback?.let {
                    succCallback()
                }
            } catch (e: IOException) {
                e.printStackTrace()
                failCallback?.let {
                    failCallback.invoke("打印失败:$e")
                }
            }
        } else {
            failCallback?.let {
                failCallback.invoke("位图获取失败!")
            }
        }
        bitmap?.recycle()
    }

    private fun printContent_paida(
        orderItemSaleBean: OrderItemSaleBean,
        orderSaleBean: OrderSaleBean,
        succCallback: (() -> Unit)? = null,
        failCallback: ((String) -> Unit)?
    ) {
        try {
            var label_json = PrefUtils.getInstance().getString(KEY_PRINTLABEL_JSON, "")
            if (label_json.isNullOrBlank() || label_json.length < 10) {
                return
            }
            val gson = com.google.gson.Gson()
            val layoutInfo = gson.fromJson(label_json, LayoutInfo::class.java)


            var bitmap =
                BitMapUtils.renderLayoutToBitmap(layoutInfo, orderSaleBean, orderItemSaleBean)

            if (bitmap != null) {
                val mPrinter = PrinterAPI.getInstance()
                mPrinter.printFeed()
                mPrinter.printRasterBitmap(bitmap)
                mPrinter.printFeed()
                mPrinter.printFeed()
                val ret = mPrinter.cutPaper(66, 0)
                if (ret == PrinterAPI.SUCCESS) {
                    succCallback?.let {
                        succCallback()
                    }
                } else {
                    failCallback?.let {
                        failCallback.invoke("打印失败!")
                    }
                }
            } else {
                failCallback?.let {
                    failCallback.invoke("位图获取失败!")
                }
            }
            bitmap?.recycle()
        } catch (e: Exception) {
            failCallback?.let {
                failCallback.invoke("打印失败:${e.toString()}")
            }
        }
    }

    private fun printContent_kuaimai2(
        orderItemSaleBean: OrderItemSaleBean,
        orderSaleBean: OrderSaleBean,
        succCallback: (() -> Unit)? = null,
        failCallback: ((String) -> Unit)?
    ) {
        var label_json = PrefUtils.getInstance().getString(KEY_PRINTLABEL_JSON, "")
        if (label_json.isNullOrBlank() || label_json.length < 10) {
            return
        }
        val gson = com.google.gson.Gson()
        val layoutInfo = gson.fromJson(label_json, LayoutInfo::class.java)


        var bitmap =
            BitMapUtils.renderLayoutToBitmap(layoutInfo, orderSaleBean, orderItemSaleBean)

        if (bitmap != null) {
            val kmPrinter = KmPrinter()
            kmPrinter.addSize(layoutInfo.labelWidth, layoutInfo.labelHeight)
                .addCls()
                .addBitmap(0, 0, 0, bitmap)
                .addPrint(1, 1)
            var data = kmPrinter.printCmd

            KmUsb.getInstance().writeData(data, object : KmUsbAdapter() {
                override fun writeSuccess() {
                    super.writeSuccess()
                    succCallback?.let {
                        succCallback()
                    }
                }

                override fun writeFail(reason: String) {
                    super.writeFail(reason)
                    failCallback?.let {
                        failCallback.invoke(reason)
                    }
                }
            })
        } else {
            failCallback?.let {
                failCallback.invoke("位图获取失败!")
            }
        }


        bitmap?.recycle()

    }

    private suspend fun printContent_kuaimai(
        orderItemSaleBean: OrderItemSaleBean,
        succCallback: (() -> Unit)? = null,
        failCallback: ((String) -> Unit)?
    ) {
        val kmPrinter = KmPrinter()


        //分拣量计算----称重:使用主单位----非称重:使用订货单位即可
        var sortCount = "0"
        var sortUnit = ""
        if (orderItemSaleBean.isWeigh) {
            sortCount = orderItemSaleBean.actualWeight.toString()
            sortUnit = orderItemSaleBean.transUomName!!
        } else {
            sortCount = orderItemSaleBean.actualQuantity.toString()
            sortUnit = orderItemSaleBean.transUomName!!
        }
        //格式化框号
        var index = String.format(Locale.US, "%03d", orderItemSaleBean.index2)
        kmPrinter.addSize(58, 40)
            .addCls()
            .addText(10, 10, "TSS24.BF2", 0, 1, 1, 0, "线路:${orderItemSaleBean.pathName}")
            .addText(10, 44, "TSS24.BF2", 0, 1, 1, 0, "框号:$index")
            .addBar(10, 74, 460, 3)
            .addText(10, 86, "TSS24.BF2", 0, 1, 1, 0, "货品名称:" + orderItemSaleBean.productName)
//            .addText(10, 120, "TSS24.BF2", 0, 1, 1, 0, "规格:"+orderItemBean.spec)
            .addText(
                10,
                120,
                "TSS24.BF2",
                0,
                1,
                1,
                0,
                "订单量:" + orderItemSaleBean.transQty + orderItemSaleBean.transUomName
            )//订货单位--1条

            .addText(
                260,
                120,
                "TSS24.BF2",
                0,
                1,
                1,
                0,
                "分拣量:$sortCount$sortUnit"
            ) //使用主单位即可------2斤


            .addText(
                10,
                240,
                "TSS24.BF2",
                0,
                1,
                1,
                0,
                "客户名称:" + orderItemSaleBean.soldToCustName
            )
            .addText(10, 280, "TSS24.BF2", 0, 1, 1, 0, "分拣日期:" + DateUtil.getDate_hms())
            .addPrint(1, 1)

        val data = kmPrinter.printCmd

        KmUsb.getInstance().writeData(data, object : KmUsbAdapter() {
            override fun writeSuccess() {
                super.writeSuccess()
                succCallback?.let {
                    succCallback()
                }
            }

            override fun writeFail(reason: String) {
                super.writeFail(reason)
                failCallback?.let {
                    failCallback.invoke(reason)
                }
            }
        })
    }
}







































