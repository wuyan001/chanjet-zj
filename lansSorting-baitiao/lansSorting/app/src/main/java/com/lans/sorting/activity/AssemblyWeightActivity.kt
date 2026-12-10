package com.lans.sorting.activity

import android.app.Activity
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cn.com.tcsl.fengxing.device.bluetooth_scan.DeviceItem
import cn.com.tcsl.fengxing.device.bluetooth_scan.ScanBleDialog
import cn.com.tcsl.fengxing.device.bluetooth_scan.ScanConstants
import cn.com.tcsl.fengxing.device.bluetooth_scan.ScanFilter
import com.ble.mylibrary.outdevice.LScaleHelper
import com.lans.sorting.R
import com.lans.sorting.base.mvi.BaseMviActivity
import com.lans.sorting.config.settingvalue_printer_model
import com.lans.sorting.databinding.ActivityAssemblyWeightBinding
import com.lans.sorting.ext.setOnDebounceClickListener
import com.lans.sorting.utils.PrinterUtils
import com.lans.sorting.utils.T
import com.lans.sorting.viewmodel.AssemblyWeightViewmodel
import com.lans.sorting.viewmodel.CustomerGoodsWeightViewmodel
import com.lans.sorting.views.PopNumberKeyboard
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AssemblyWeightActivity : BaseMviActivity<AssemblyWeightViewmodel,ActivityAssemblyWeightBinding>(R.layout.activity_assembly_weight) {
    override fun initView() {

        setTitles("组装拆卸单")
        //点击事件
        binding.layoutDevice.btWeight.setOnClickListener {
            searchBlue()
        }
        binding.layoutDevice.btPrinter.setOnClickListener {v->
            lifecycleScope.launch {
                PrinterUtils.initPrinter(this@AssemblyWeightActivity, connectCallback = {
                    binding.layoutDevice.btPrinter.setBackgroundResource(R.drawable.icon_printer_conn)
                    T.showShortCenter("打印机连接成功")
                }, failCallback = {
                    binding.layoutDevice.btPrinter.setBackgroundResource(R.drawable.icon_printer_dis)
                    T.showSnackbarShort(v,it)
                })
            }
        }
        //初始化打印机及状态
        if (settingvalue_printer_model != 0){
            lifecycleScope.launch {
                PrinterUtils.initPrinter(this@AssemblyWeightActivity, connectCallback = {
                    runOnUiThread {
                        binding.layoutDevice.btPrinter.setBackgroundResource(R.drawable.icon_printer_conn)
                        T.showShortCenter("打印机连接成功")
                    }
                }, failCallback = {
                    runOnUiThread {
                        binding.layoutDevice.btPrinter.setBackgroundResource(R.drawable.icon_printer_dis)
                        T.showShortCenter(it)
                    }
                })
            }
        }

        //初始化电子秤状态
        val isConnected = LScaleHelper.getInstance().isConnected
        if (isConnected){
            binding.layoutDevice.btWeight.setBackgroundResource(R.drawable.icon_ly_on)
        }else{
            binding.layoutDevice.btWeight.setBackgroundResource(R.drawable.icon_ly_no)
        }


        binding.cbManually.setOnCheckedChangeListener { buttonView, isChecked ->
            vm.cb_manually = isChecked
        }
        //读取重量
        vm.registerScaleDataCallback()




    }
    fun searchBlue() {
        val filter = mutableListOf(
            ScanFilter(ScanConstants.DEVICE_SCALE, "ble"),
            ScanFilter(ScanConstants.DEVICE_SCALE, "br"),
            ScanFilter(ScanConstants.DEVICE_SCALE, "BR")
        )
        ScanBleDialog(this, filter, object : ScanBleDialog.ChooseDeviceListener {
            override fun onDeviceChoose(deviceItem: DeviceItem) {
                val device = deviceItem.bluetoothDevice
                lifecycleScope.launch {
                    vm.connect(device)
                }
            }
        }).show()
    }
    override fun initObserver() {
        stateFlowHandle(vm.uiStateFlow) {
            when (it) {
                //电子秤状态
                is CustomerGoodsWeightViewmodel.WeightStates.ScaleState -> updateScaleState(it.code)
            }
        }
    }

    override fun initBiz() {

    }




    private fun updateScaleState(code: Int) {
        when (code) {
            1 -> {
                T.showShort("连接成功")
                binding.layoutDevice.btWeight.setBackgroundResource(R.drawable.icon_ly_on)

            }

            2 -> {
                T.showShort("连接失败,自动重连")
            }

            21 -> {
                T.showShort("有usb设备连接")
            }

            3 -> {
                updateWeightDisconnectUI()
//                T.showShort("连接主动断开")
            }

            31 -> {
                updateWeightDisconnectUI()
                T.showShort("连接意外断开")
            }

            32 -> {
                //判断蓝牙是否连接着
//                T.showShort("未检测到usb设备")

            }

            33 -> {
                T.showShort("usb线故障")
            }

            4 -> T.showShort("过载")
            5 -> T.showShort("负重")
            else -> {
                //   val statetext = "未知故障" //usb校验
                //   T.showShort(statetext)
            }
        }
    }

    fun updateWeightDisconnectUI(){
        binding.layoutDevice.tvData.text = "X"
    }
}






























