package com.lans.sorting.fragments

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.hardware.usb.UsbManager
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.children
import com.lans.sorting.R
import com.lans.sorting.adapters.PrinterAdapter
import com.lans.sorting.base.common.BaseFragment
import com.lans.sorting.config.KEY_PRINTERLEIJIMODE
import com.lans.sorting.config.KEY_PRINTERMODE
import com.lans.sorting.config.LeijiPrintModel
import com.lans.sorting.config.settingvalue_printer_leiji_model
import com.lans.sorting.config.settingvalue_printer_model
import com.lans.sorting.databinding.FragmentSystemsettingBinding
import com.lans.sorting.utils.PrefUtils
import org.w3c.dom.Text

class SystemSettingFragment :
    BaseFragment<FragmentSystemsettingBinding>(R.layout.fragment_systemsetting) {




    private val adapter: PrinterAdapter = PrinterAdapter().apply {
        isEmptyViewEnable = true
    }

    override fun initParams() {

        val manager = activity?.getSystemService(Context.USB_SERVICE) as UsbManager
        val devices = manager.deviceList
        adapter.submitList(devices.values.toList())
        if (binding.swp.isRefreshing) {
            binding.swp.isRefreshing = false
        }
    }

    override fun initView() {
        when (settingvalue_printer_model) {
            0 -> binding.rb0.isChecked = true
            1 -> binding.rb1.isChecked = true
            2 -> binding.rb2.isChecked = true
            3 -> binding.rb3.isChecked = true
        }

        when (settingvalue_printer_leiji_model) {
            LeijiPrintModel.tongyi -> binding.rbLeiji0.isChecked = true //统一打印
            LeijiPrintModel.danci -> binding.rbLeiji1.isChecked = true //单次打印
        }


        adapter.setEmptyViewLayout(requireContext(), R.layout.statelayout_empty)
        binding.rec.adapter = adapter

        binding.swp.setOnRefreshListener {
            initParams()
        }


        binding.rgPrinter.setOnCheckedChangeListener { group, checkedId ->
            var printer_model = settingvalue_printer_model
            when (checkedId) {
                R.id.rb_0 -> printer_model = 0
                R.id.rb_1 -> printer_model = 1
                R.id.rb_2 -> printer_model = 2
                R.id.rb_3 -> printer_model = 3
            }
            settingvalue_printer_model = printer_model
            PrefUtils.getInstance().putInt(KEY_PRINTERMODE, settingvalue_printer_model)
        }

        binding.rgPrinterLeiji.setOnCheckedChangeListener { group, checkedId ->
            var printer_leiji_model = settingvalue_printer_leiji_model
            when (checkedId) {
                R.id.rb_leiji_0 -> printer_leiji_model = LeijiPrintModel.tongyi
                R.id.rb_leiji_1 -> printer_leiji_model = LeijiPrintModel.danci
            }
            settingvalue_printer_leiji_model = printer_leiji_model
            PrefUtils.getInstance().putInt(KEY_PRINTERLEIJIMODE, settingvalue_printer_leiji_model)
        }
    }



    override fun initValue() {

    }


}