package com.lans.sorting.dto

import android.util.Log
import com.gainscha.sdk2.ConnectionListener
import com.gainscha.sdk2.Printer
import com.lans.sorting.config.isConnected_printer

class JiaboPrinterConnectListener(val connectCallback: (() -> Unit)?,
                                  val failCallback: ((String) -> Unit)?) : ConnectionListener {
    override fun onPrinterConnected(printer: Printer?) {
        Log.i("456","printer::连接上了")
        isConnected_printer = true
        connectCallback?.let {
            it()
        }
    }

    override fun onPrinterConnectFail(printer: Printer?) {
        isConnected_printer = false
        Log.i("456","printer::连接失败了22")

        failCallback?.let {
            failCallback.invoke("连接失败")
        }
    }

    override fun onPrinterDisconnect(printer: Printer?) {
        isConnected_printer = false
        Log.i("456","printer::连接断开了")

        failCallback?.let {
            failCallback.invoke("连接断开")
        }
    }
}