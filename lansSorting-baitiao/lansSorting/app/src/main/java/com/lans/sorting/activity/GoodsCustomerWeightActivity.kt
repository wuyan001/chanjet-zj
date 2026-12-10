package com.lans.sorting.activity

import android.text.TextUtils
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import cn.com.tcsl.fengxing.device.bluetooth_scan.DeviceItem
import cn.com.tcsl.fengxing.device.bluetooth_scan.ScanBleDialog
import cn.com.tcsl.fengxing.device.bluetooth_scan.ScanConstants
import cn.com.tcsl.fengxing.device.bluetooth_scan.ScanFilter
import com.ble.mylibrary.outdevice.LScaleHelper
import com.google.android.material.button.MaterialButton
import com.lans.sorting.R
import com.lans.sorting.base.mvi.BaseMviActivity
import com.lans.sorting.base.mvi.InitDataIntent
import com.lans.sorting.bean.GoodsSaleCollectBean
import com.lans.sorting.config.settingvalue_printer_model
import com.lans.sorting.databinding.ActivityGoodsCustomerWeightBinding
import com.lans.sorting.helper.SpaceItemDecoration_gridlayout
import com.lans.sorting.utils.PrinterUtils
import com.lans.sorting.utils.T
import com.lans.sorting.viewmodel.GoodsCustomerWeightViewmodel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode


@AndroidEntryPoint
class GoodsCustomerWeightActivity : BaseMviActivity<GoodsCustomerWeightViewmodel,ActivityGoodsCustomerWeightBinding>(R.layout.activity_goods_customer_weight) {
//    val storageList = listOf(
//        StorageBean(lotNo = "PC20260810001", remainBaseOnHandQty = BigDecimal("120.5"), remainAuxOnHandQty = BigDecimal.ONE),
//        StorageBean(lotNo = "PC20260810002", remainBaseOnHandQty = BigDecimal("85.3"), remainAuxOnHandQty = BigDecimal("0.5")),
//        StorageBean(lotNo = "PC20260810003", remainBaseOnHandQty = BigDecimal("62.8"), remainAuxOnHandQty = BigDecimal.ONE)
//    )




    override fun initView() {
        val pojo:GoodsSaleCollectBean = intent.getParcelableExtra("bean")!!
        setTitles(pojo.productName!!)
        vm.pojo = pojo
        showSearchBar("请输入客户名称") { etText ->
            if (TextUtils.isEmpty(etText)) {
                vm.adapter.submitList(vm.list_data)
            } else {
                val newlist = vm.list_data?.filter {
                    it.soldToCustName?.contains(etText) ?: false }
                vm.adapter.submitList(newlist)
            }
        }
        binding.layoutDevice.tvNameRight.isSelected = true
//        if (!pojo.pigFlag){
        if (!pojo.lotCtrl){
//            binding.layoutPig.layoutStorage.visibility = View.GONE
            binding.llStorage.visibility = View.GONE
        }else{
            initStorage()

        }
        //rec,swp初始化
        binding.rec.addItemDecoration(SpaceItemDecoration_gridlayout(30, 3))
        binding.rec.adapter = vm.adapter


        binding.swp.setOnRefreshListener {
            binding_base.etSearch.text.clear()
            vm.requestDeail()
        }
        //多选
        binding.btDuoxuan.setOnClickListener {
            val bt = it as MaterialButton
            if (vm.multiSelect) {
                bt.setTextColor(ContextCompat.getColor(this, R.color.purple_500)) //主题颜色
                bt.setBackgroundColor(ContextCompat.getColor(this, R.color.transparent))

                binding.btQuanxuan.setTextColor(ContextCompat.getColor(this, R.color.purple_500)) //主题颜色
                binding.btQuanxuan.setBackgroundColor(ContextCompat.getColor(this, R.color.transparent))
            } else {
                bt.setTextColor(ContextCompat.getColor(this, R.color.white))
                bt.setBackgroundColor(ContextCompat.getColor(this, R.color.red))
            }
            vm.multiSelect = !vm.multiSelect
            vm.adapter.setMultiSelect(vm.multiSelect)
        }

        //全选
        binding.btQuanxuan.setOnClickListener {
            val bt = it as MaterialButton
            if (vm.multiSelect) {
                bt.setTextColor(ContextCompat.getColor(this, R.color.purple_500)) //主题颜色
                bt.setBackgroundColor(ContextCompat.getColor(this, R.color.transparent))

                binding.btDuoxuan.setTextColor(ContextCompat.getColor(this, R.color.purple_500)) //主题颜色
                binding.btDuoxuan.setBackgroundColor(ContextCompat.getColor(this, R.color.transparent))
            } else {
                bt.setTextColor(ContextCompat.getColor(this, R.color.white))
                bt.setBackgroundColor(ContextCompat.getColor(this, R.color.red))
            }
            vm.multiSelect = !vm.multiSelect
            vm.adapter.setMultiSelect(vm.multiSelect)

            if (vm.multiSelect){
                vm.adapter.list_multi_items.clear()//清空选择--然后再添加
                val list_all_items =  vm.adapter.items
                vm.adapter.list_multi_items.addAll(list_all_items)

            }


        }


        binding.btReset.setOnClickListener {  v->
            val list_multi_items =vm.adapter.list_multi_items
            vm.resetSort(v,list_multi_items)
        }

        //点击事件
        binding.layoutDevice.btWeight.setOnClickListener {
            searchBlue()
        }
        binding.layoutDevice.btPrinter.setOnClickListener {v->
            lifecycleScope.launch {
                PrinterUtils.initPrinter(this@GoodsCustomerWeightActivity, connectCallback = {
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
                PrinterUtils.initPrinter(this@GoodsCustomerWeightActivity, connectCallback = {
                    binding.layoutDevice.btPrinter.setBackgroundResource(R.drawable.icon_printer_conn)
                    T.showShortCenter("打印机连接成功")
                }, failCallback = {
                    binding.layoutDevice.btPrinter.setBackgroundResource(R.drawable.icon_printer_dis)
                    T.showShortCenter(it)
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
        //读取重量
        vm.registerScaleDataCallback()




    }






    private fun updateSelectedCount() {
        binding.layoutPig.tvSelectedCount.text = "已选择(${vm.adapterSelected.itemCount})"
    }

    private fun updateAvailableCount() {
        binding.layoutPig.tvAvailableCount.text = "可选(${vm.adapterStorage.itemCount})"
    }

    private fun setStorageTabSelected(selectedButton: MaterialButton) {
        val selected = ContextCompat.getColor(this, R.color.white)
        val selectedBg = ContextCompat.getColor(this, R.color.purple_500)
//        val unselected = ContextCompat.getColor(this, R.color.purple_500)
        val unselected = ContextCompat.getColor(this, R.color.white)
        val transparent = ContextCompat.getColor(this, R.color.transparent)

        val buttons = listOf(binding.layoutPig.btStorageAll, binding.layoutPig.btStorageFull, binding.layoutPig.btStorageHalf)
        for (bt in buttons) {
            if (bt == selectedButton) {
                bt.setTextColor(selected)
                bt.setBackgroundColor(selectedBg)
            } else {
                bt.setTextColor(unselected)
                bt.setBackgroundColor(transparent)
            }
        }
    }

    private fun initStorage() {

        //添加分割线
        val decoration = DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        decoration.setDrawable(ContextCompat.getDrawable(this, com.lans.sorting.R.drawable.divider_white)!!)


        binding.layoutPig.recStorageSelected.addItemDecoration(decoration)
        binding.layoutPig.recStorageSelected.adapter = vm.adapterSelected


//        binding.layoutPig.recStorage.addItemDecoration(decoration)
        binding.layoutPig.recStorage.adapter = vm.adapterStorage

        vm.adapterStorage.submitList(vm.storageList)
        updateAvailableCount()

        binding.layoutPig.swpStorage.setOnRefreshListener {
            setStorageTabSelected(binding.layoutPig.btStorageAll)
            vm.requestStorage()


        }

        //标题栏点击: 全部/整头/半头
        binding.layoutPig.btStorageAll.setOnClickListener {
            vm. adapterStorage.submitList(vm.storageList)
            updateAvailableCount()
            setStorageTabSelected(binding.layoutPig.btStorageAll)
        }
        //整头---母件
        binding.layoutPig.btStorageFull.setOnClickListener {
//            val list = vm.storageList.filter { it.remainAuxOnHandQty.compareTo(BigDecimal.ONE) == 0  }
            val item = vm.selectOrderItemFlow.value
            val list = vm.storageList.filter { it.productCode != item.productCode }
            vm.adapterStorage.submitList(list)
            updateAvailableCount()
            setStorageTabSelected(binding.layoutPig.btStorageFull)
        }
        //半头---当前物料
        binding.layoutPig.btStorageHalf.setOnClickListener {
//            val list = vm.storageList.filter { it.remainAuxOnHandQty.compareTo(BigDecimal.ONE) != 0  }
            val item = vm.selectOrderItemFlow.value
            val list = vm.storageList.filter { it.productCode == item.productCode }
            vm.adapterStorage.submitList(list)
            updateAvailableCount()
            setStorageTabSelected(binding.layoutPig.btStorageHalf)
        }

        //默认选中全部
        setStorageTabSelected(binding.layoutPig.btStorageAll)

        //搜索图标点击
        binding.layoutPig.ivSearch.setOnClickListener {
            T.showShort("搜索库存")
        }
    }

    override fun initObserver() {
        stateFlowHandle(vm.uiStateFlow) {
            when (it) {
                is GoodsCustomerWeightViewmodel.WeightStates.SwpLoadFinish -> {
                    binding.swp.isRefreshing = false
                    binding.layoutPig.swpStorage.isRefreshing  = false
                }
                //电子秤状态
                is GoodsCustomerWeightViewmodel.WeightStates.ScaleState -> updateScaleState(it.code)
                is GoodsCustomerWeightViewmodel.WeightStates.ClearMultiSelectState ->clearmultiSelect()
                is GoodsCustomerWeightViewmodel.WeightStates.updateAvailableLotCount -> updateAvailableCount()
            }
        }
    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_select, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_select) {
            T.showShort("筛选")

        }
        return true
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
    override fun initBiz() {
        lifecycleScope.launch(Dispatchers.IO) {
            delay(300) //页面跳转默认时间--300ms
            vm.dispatch(InitDataIntent())
        }
    }
    fun clearmultiSelect() {
        vm.multiSelect = false
        vm.adapter.setMultiSelect(false)
        binding.btDuoxuan.setTextColor(ContextCompat.getColor(this, R.color.purple_500)) //主题颜色
        binding.btDuoxuan.setBackgroundColor(ContextCompat.getColor(this, R.color.transparent))

        binding.btQuanxuan.setTextColor(ContextCompat.getColor(this, R.color.purple_500)) //主题颜色
        binding.btQuanxuan.setBackgroundColor(ContextCompat.getColor(this, R.color.transparent))
    }

}