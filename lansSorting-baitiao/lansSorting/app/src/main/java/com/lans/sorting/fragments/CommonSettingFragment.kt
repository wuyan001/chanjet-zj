package com.lans.sorting.fragments

import android.annotation.SuppressLint
import android.graphics.Color
import android.util.Log
import androidx.core.text.bold
import androidx.core.text.buildSpannedString
import androidx.core.text.color
import androidx.core.text.italic
import androidx.core.text.scale
import androidx.lifecycle.lifecycleScope
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.list.listItems
import com.lans.sorting.R
import com.lans.sorting.base.common.BaseFragment
import com.lans.sorting.config.KEY_AICODE
import com.lans.sorting.config.KEY_OPENCAMERA
import com.lans.sorting.config.KEY_ORDERAUTOUPLOAD
import com.lans.sorting.config.KEY_ORDERREQUESTDATEDEFAULT
import com.lans.sorting.config.KEY_PRICEUPDATE
import com.lans.sorting.config.KEY_SMQGLOBAL
import com.lans.sorting.config.KEY_TAKEPHOTO
import com.lans.sorting.config.KEY_WEIGHTCHECKOFFSETVALUE
import com.lans.sorting.config.KEY_WEIGHTMODE
import com.lans.sorting.config.KEY_WEIGHTOPENCHECKOFFSET
import com.lans.sorting.config.KEY_WEIGHTSHOWNUM
import com.lans.sorting.config.settingvalue_open_camera
import com.lans.sorting.config.settingvalue_open_checkweightoffset
import com.lans.sorting.config.settingvalue_order_autoupload
import com.lans.sorting.config.settingvalue_orderdate_default
import com.lans.sorting.config.settingvalue_price_update
import com.lans.sorting.config.settingvalue_smq_global
import com.lans.sorting.config.settingvalue_takephoto
import com.lans.sorting.config.settingvalue_weight_mode
import com.lans.sorting.config.settingvalue_weight_offset
import com.lans.sorting.config.settingvalue_weight_shownum
import com.lans.sorting.databinding.FragmentCommonsettingBinding
import com.lans.sorting.utils.LogsFileUtils
import com.lans.sorting.utils.PrefUtils
import com.lans.sorting.utils.T
import com.lans.sorting.views.PopNumberKeyboard
import com.shifang.recognition.SFAiFreshManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.InputStreamReader
import java.nio.charset.Charset
import java.util.Properties

class CommonSettingFragment :
    BaseFragment<FragmentCommonsettingBinding>(R.layout.fragment_commonsetting) {
    val listcode = mutableListOf<String>()
    lateinit var aicode: String
    override fun initParams() {
    }

    @SuppressLint("CheckResult")
    override fun initView() {
//        val  camera_open = PrefUtils.getInstance().getBoolean(KEY_OPENCAMERA,false)
//        val  camera_takephone = PrefUtils.getInstance().getBoolean(KEY_TAKEPHOTO,false)
//        val  weight_identify = PrefUtils.getInstance().getBoolean(KEY_IDENTIFYWEIGHT,true)

        binding.swPhoto1.isChecked = settingvalue_open_camera
        binding.swPhoto2.isChecked = settingvalue_takephoto
        binding.swAutoupload.isChecked = settingvalue_order_autoupload
        binding.swWeightOffset.isChecked = settingvalue_open_checkweightoffset
        binding.tvWeightoffsetvalue.text = settingvalue_weight_offset
        binding.swSmq.isChecked = settingvalue_smq_global
        binding.swUpdatePrice.isChecked = settingvalue_price_update
        when (settingvalue_weight_shownum) {
            0 -> binding.rb0.isChecked = true
            1 -> binding.rb1.isChecked = true
            2 -> binding.rb2.isChecked = true
            3 -> binding.rb3.isChecked = true
        }

        when (settingvalue_weight_mode) {
            1 -> binding.rb11.isChecked = true
            2 -> binding.rb22.isChecked = true
        }

        //默认请求单据日期
        when (settingvalue_orderdate_default) {
            0 -> binding.rbDate0.isChecked = true
            1 -> binding.rbDate1.isChecked = true
            2 -> binding.rbDate2.isChecked = true
        }


        binding.tvAiActivecode.setOnLongClickListener {
            if (listcode.isEmpty()) {
                T.showShortCenter("没有可用AI激活码!")
            } else {
                MaterialDialog(requireContext()).show {
                    title(text = "请选择")
                    listItems(items = listcode) { dialog, index, text ->
                        aicode = text.split("- ")[1].trim()
                        binding.tvAiActivecode.text = aicode
                        lifecycleScope.launch(Dispatchers.IO) {
                            PrefUtils.getInstance().putString(KEY_AICODE, aicode)
                        }
                    }
                }
            }

            return@setOnLongClickListener true
        }
        binding.btCleardataAi.setOnClickListener {
            MaterialDialog(requireContext())
                .show {
                    message(text = "确认清空ai学习数据吗")
                    positiveButton {
                        clearDataAi()
                    }
                    negativeButton(text = "取消")
                }
        }
        binding.swPhoto1.setOnCheckedChangeListener { _, isChecked ->
            PrefUtils.getInstance().putBoolean(KEY_OPENCAMERA, isChecked)
            settingvalue_open_camera = isChecked
            if (!isChecked) {
                PrefUtils.getInstance().putBoolean(KEY_TAKEPHOTO, false)
                binding.swPhoto2.isChecked = false
                settingvalue_takephoto = false
            }
        }
        binding.swPhoto2.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked && binding.swPhoto1.isChecked) {
                PrefUtils.getInstance().putBoolean(KEY_TAKEPHOTO, isChecked)
                settingvalue_takephoto = true
            } else {
                buttonView.isChecked = false
                PrefUtils.getInstance().putBoolean(KEY_TAKEPHOTO, false)
                settingvalue_takephoto = false
                T.showShortCenter("要保存图片,请先开启相机")
            }
        }
        binding.swWeightOffset.setOnCheckedChangeListener { _, isChecked ->
            settingvalue_open_checkweightoffset = isChecked
            PrefUtils.getInstance().putBoolean(KEY_WEIGHTOPENCHECKOFFSET, isChecked)

        }
        binding.swUpdatePrice.setOnCheckedChangeListener { _, isChecked ->
            settingvalue_price_update = isChecked
            PrefUtils.getInstance().putBoolean(KEY_PRICEUPDATE, isChecked)

        }
        binding.swAutoupload.setOnCheckedChangeListener { _, isChecked ->
            settingvalue_order_autoupload = isChecked
            PrefUtils.getInstance().putBoolean(KEY_ORDERAUTOUPLOAD, isChecked)

        }
        binding.swSmq.setOnCheckedChangeListener { _, isChecked ->
            settingvalue_smq_global = isChecked
            PrefUtils.getInstance().putBoolean(KEY_SMQGLOBAL, isChecked)

        }
        binding.tvWeightoffsetvalue.setOnClickListener {
            if (settingvalue_open_checkweightoffset) {
                val pop =
                    PopNumberKeyboard.Builder(requireActivity()).setArg1("阈值:").setDecimalMode()
                        .setCallEnter { result ->
                            binding.tvWeightoffsetvalue.text = result.toString()
                            PrefUtils.getInstance()
                                .putString(KEY_WEIGHTCHECKOFFSETVALUE, result.toString())
                            settingvalue_weight_offset = result.toString()
                        }.build()
                pop.showPop()
            } else {
                MaterialDialog(requireContext()).show {
                    title(text = "提示")
                    message(text = "是否要开启称重数据校验")
                    positiveButton(text = "是") {
                        settingvalue_open_checkweightoffset = true
                        binding.swWeightOffset.isChecked = true
                        PrefUtils.getInstance().putBoolean(KEY_WEIGHTOPENCHECKOFFSET, true)
                    }
                    negativeButton(text = "否")
                }
            }

        }

        binding.btClearLog.setOnClickListener {
            lifecycleScope.launch {
                loadingProgress.show()
                LogsFileUtils.clearLogsFile()
                calLogFileSize()
                loadingProgress.dismiss()
                T.showShortCenter("已清理完成")
            }
        }

        binding.rgWeightNum.setOnCheckedChangeListener { group, checkedId ->
            var num = settingvalue_weight_shownum
            when (checkedId) {
                R.id.rb_0 -> num = 0
                R.id.rb_1 -> num = 1
                R.id.rb_2 -> num = 2
                R.id.rb_3 -> num = 3
            }
            settingvalue_weight_shownum = num
            PrefUtils.getInstance().putInt(KEY_WEIGHTSHOWNUM,num)
        }


        binding.rgWeightMode.setOnCheckedChangeListener { group, checkedId ->
            var num = settingvalue_weight_mode
            when (checkedId) {
                R.id.rb_11 -> num = 1   //直接抹零
                R.id.rb_22 -> num = 2   //四舍五入
            }
            settingvalue_weight_mode = num
            PrefUtils.getInstance().putInt(KEY_WEIGHTMODE,num)
        }
//单据日期
        binding.rgRequestDate.setOnCheckedChangeListener { group, checkedId ->
            var date_index = settingvalue_orderdate_default

            when (checkedId) {
                R.id.rb_date0 -> date_index = 0   //昨天
                R.id.rb_date1 -> date_index = 1   //今天
                R.id.rb_date2 -> date_index = 2   //所有未完成的
            }
            settingvalue_orderdate_default = date_index
            PrefUtils.getInstance().putInt(KEY_ORDERREQUESTDATEDEFAULT,date_index)
        }


//        binding.swIdentifyWeight.setOnCheckedChangeListener { _, isChecked ->
//            PrefUtils.getInstance().putBoolean(KEY_IDENTIFYWEIGHT, isChecked)
//        }
    }

    private fun clearDataAi() {
        lifecycleScope.launch(Dispatchers.IO) {
            Log.i("lsg", "开始清除ai数据")
            SFAiFreshManager.getInstance(requireContext()).clearAllProductFeature()
        }
    }

    override fun initValue() {
        lifecycleScope.launch(Dispatchers.IO) {
            aicode = PrefUtils.getInstance().getString(KEY_AICODE, "")
            withContext(Dispatchers.Main) {
                binding.tvAiActivecode.text = aicode
            }
            readConfigFile()
            calLogFileSize()
        }

    }

    private suspend fun calLogFileSize() {
        val cachessize = LogsFileUtils.calCacheSize()
        val cache_color = buildSpannedString {
            append("日志文件:")
            color(Color.BLACK) {
                italic {
                    bold {
                        scale(1.1f) {
                            append(cachessize)
                        }
                    }
                }
            }
        }

        withContext(Dispatchers.Main) {
            binding.tvCaches.text = cache_color
        }
    }

    private fun readConfigFile() {
        val file_config = File(requireContext().externalCacheDir, "lans.txt")
        if (file_config.exists()) {
            val prop = Properties()
            val file_reader =
                InputStreamReader(FileInputStream(file_config), Charset.forName("UTF-8"))
            prop.load(file_reader)
            for (item: String in prop.stringPropertyNames()) {
                if (item.contains("aicode")) {
                    listcode.add(item + "- " + prop.getProperty(item))
                }
            }
        }

    }

}