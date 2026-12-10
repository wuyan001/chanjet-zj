package com.lans.sorting.activity

import android.Manifest
import android.app.ActivityOptions
import android.content.Intent
import android.os.Build
import android.view.Menu
import androidx.activity.OnBackPressedCallback
import androidx.annotation.RequiresApi
import androidx.lifecycle.lifecycleScope
import com.alibaba.fastjson.JSON
import com.ble.mylibrary.LansManager
import com.lans.sorting.LoginActivity
import com.lans.sorting.MainApp
import com.lans.sorting.R
import com.lans.sorting.ai.AICONFIG
import com.lans.sorting.base.common.BaseActivity
import com.lans.sorting.base.net.RetrofitUtil
import com.lans.sorting.bean.UserBean
import com.lans.sorting.config.KEY_OPENCAMERA
import com.lans.sorting.config.KEY_ORDERAUTOUPLOAD
import com.lans.sorting.config.KEY_ORDERREQUESTDATEDEFAULT
import com.lans.sorting.config.KEY_PRICEUPDATE
import com.lans.sorting.config.KEY_PRINTERLEIJIMODE
import com.lans.sorting.config.KEY_PRINTERMODE
import com.lans.sorting.config.KEY_PRINTLABEL_JSON
import com.lans.sorting.config.KEY_SMQGLOBAL
import com.lans.sorting.config.KEY_TAKEPHOTO
import com.lans.sorting.config.KEY_USERBEAN
import com.lans.sorting.config.KEY_WEIGHTCHECKOFFSETVALUE
import com.lans.sorting.config.KEY_WEIGHTMODE
import com.lans.sorting.config.KEY_WEIGHTOPENCHECKOFFSET
import com.lans.sorting.config.KEY_WEIGHTSHOWNUM
import com.lans.sorting.config.settingvalue_printer_model
import com.lans.sorting.config.settingvalue_open_camera
import com.lans.sorting.config.settingvalue_open_checkweightoffset
import com.lans.sorting.config.settingvalue_order_autoupload
import com.lans.sorting.config.settingvalue_orderdate_default
import com.lans.sorting.config.settingvalue_price_update
import com.lans.sorting.config.settingvalue_printer_leiji_model
import com.lans.sorting.config.settingvalue_smq_global
import com.lans.sorting.config.settingvalue_takephoto
import com.lans.sorting.config.settingvalue_weight_mode
import com.lans.sorting.config.settingvalue_weight_offset
import com.lans.sorting.config.settingvalue_weight_shownum
import com.lans.sorting.databinding.ActivityHomeBinding
import com.lans.sorting.ext.requestPermissions22
import com.lans.sorting.utils.BleAutoConnectUtils
import com.lans.sorting.utils.DateUtil
import com.lans.sorting.utils.PrefUtils
import com.lans.sorting.utils.PrinterUtils
import com.lans.sorting.utils.T
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class HomeActivity : BaseActivity<ActivityHomeBinding>() {
    @Inject
    lateinit var bleUtls: BleAutoConnectUtils
    var time = -1L
    private var permissions = ArrayList<String>()
    override fun inflateBinding(): ActivityHomeBinding = ActivityHomeBinding.inflate(layoutInflater)


    override fun initParams() {

        loadInitSetting()
        PrinterUtils.initPrinter(this)

    }

    private fun loadInitSetting() {
        lifecycleScope.launch(Dispatchers.IO) {
            settingvalue_open_camera =
                PrefUtils.getInstance().getBoolean(KEY_OPENCAMERA, settingvalue_open_camera)
            settingvalue_takephoto =
                PrefUtils.getInstance().getBoolean(KEY_TAKEPHOTO, settingvalue_takephoto)
            settingvalue_open_checkweightoffset = PrefUtils.getInstance()
                .getBoolean(KEY_WEIGHTOPENCHECKOFFSET, settingvalue_open_checkweightoffset)
            settingvalue_weight_offset = PrefUtils.getInstance()
                .getString(KEY_WEIGHTCHECKOFFSETVALUE, settingvalue_weight_offset)
            settingvalue_order_autoupload = PrefUtils.getInstance()
                .getBoolean(KEY_ORDERAUTOUPLOAD, settingvalue_order_autoupload)
            settingvalue_weight_shownum =
                PrefUtils.getInstance().getInt(KEY_WEIGHTSHOWNUM, settingvalue_weight_shownum)
            settingvalue_weight_mode =
                PrefUtils.getInstance().getInt(KEY_WEIGHTMODE, settingvalue_weight_mode)
            settingvalue_printer_model =
                PrefUtils.getInstance().getInt(KEY_PRINTERMODE, settingvalue_printer_model)
            settingvalue_printer_leiji_model =
                PrefUtils.getInstance().getInt(KEY_PRINTERLEIJIMODE, settingvalue_printer_leiji_model)
            settingvalue_smq_global =
                PrefUtils.getInstance().getBoolean(KEY_SMQGLOBAL, settingvalue_smq_global)
            settingvalue_price_update =
                PrefUtils.getInstance().getBoolean(KEY_PRICEUPDATE, settingvalue_smq_global)
            settingvalue_orderdate_default = PrefUtils.getInstance()
                .getInt(KEY_ORDERREQUESTDATEDEFAULT, settingvalue_orderdate_default)


        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun initView() {
        disBack()
//        setTitles(BaseCompany.company!!.companyname)
        showToolBarLogo()

        var json_user = PrefUtils.getInstance().getString(KEY_USERBEAN, "")
        var user = JSON.parseObject(json_user, UserBean::class.java)
        binding.tvUname.text = user.nickname
        binding.tvDate.text = "今天是 ${DateUtil.getDate_ymd()}, 星期${DateUtil.getWeekDay()}"


        listenerBackpress()
        requestBluePermissions()
        binding.ll1.setOnClickListener {
//            val intent = Intent(this, ReceiptListActivity::class.java)
            val intent = Intent(this, CustomerListActivity::class.java)
            val bundle = ActivityOptions.makeSceneTransitionAnimation(this).toBundle()
            startActivity(intent, bundle)
//            LScaleHelper.getInstance().startscan(false,null)
        }

        binding.ll2.setOnClickListener {
            val intent = Intent(this, GoodsListActivity::class.java)
            val bundle = ActivityOptions.makeSceneTransitionAnimation(this).toBundle()
            startActivity(intent, bundle)
        }


        binding.ll4.setOnClickListener {
            val intent = Intent(this, AssemblyWeightActivity::class.java)
            val bundle = ActivityOptions.makeSceneTransitionAnimation(this).toBundle()
            startActivity(intent, bundle)
        }

    }

    private fun requestBluePermissions() {
        permissions.add(Manifest.permission.BLUETOOTH)
        permissions.add(Manifest.permission.BLUETOOTH_ADMIN)
        permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { //蓝牙的权限
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            permissions.add(Manifest.permission.BLUETOOTH_ADVERTISE)
        }
        //原生相机权限
        if (!Build.MODEL.contains("msm")) { //不是msm的话,就是原生相机
//             requestPermission2(Manifest.permission.CAMERA)
            permissions.add(Manifest.permission.CAMERA)
        }

        requestPermissions22(permissions.toTypedArray(),
            allGranted = {
//                Log.i("lsg22","开始初始化,并连接")
                LansManager.getInstance().init(MainApp.APP)

            },
            denied = {
                T.showShort("请开放蓝牙权限")
            },
            explained = {
                T.showShort("请去设置中开放蓝牙权限")
            })
    }

    override fun initValue() {
        AICONFIG.instance.activeAI()
        //初始化打印机
        PrinterUtils.initPrinter(this)

        //获取标签

        initPrintLable()


    }

    private fun initPrintLable() {
        lifecycleScope.launch(Dispatchers.IO) {
//            try {
//                loadingProgress.show()
                val result = RetrofitUtil.getService().getLableByOrgId()
                if (result.code == 200) {
                    val list = result.data
                    if (!list.isNullOrEmpty()) {
                        val printLabel = list[0]
                        val json_lable = JSON.toJSONString(printLabel)
                        //保存起来
                        PrefUtils.getInstance().putString(KEY_PRINTLABEL_JSON, json_lable)
                    }
                } else {
                   withContext(Dispatchers.Main){
                       T.showLong("初始化标签失败: ${result.msg}")
                   }
                }
//            } catch (e: Exception) {
//                T.showLong("初始化标签失败: ${e.message}")
//            }
        }
    }


    private fun listenerBackpress() {
        var onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val time_curr = System.currentTimeMillis()
                if (time_curr - time <= 2000) {
                    startActivity(Intent(this@HomeActivity, LoginActivity::class.java))
                    finish()
                } else {
                    time = time_curr
                    T.showShort("再按一次,退出登陆")
                }
            }
        }
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_setting, menu)
        menu!!.findItem(R.id.action_setting).actionView!!.setOnClickListener {
            startActivity(Intent(this, SettingActivity::class.java))
        }
        return true
    }
}