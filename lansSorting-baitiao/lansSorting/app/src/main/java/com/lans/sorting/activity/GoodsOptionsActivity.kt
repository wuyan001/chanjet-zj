package com.lans.sorting.activity

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.Intent
import android.text.TextUtils
import androidx.lifecycle.lifecycleScope
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.input.input
import com.afollestad.materialdialogs.list.listItems
import com.lans.sorting.R
import com.lans.sorting.base.common.BaseActivity
import com.lans.sorting.base.net.ErrorMsgUtil
import com.lans.sorting.base.net.RetrofitUtil
import com.lans.sorting.databinding.ActivityGoodsOptionsBinding
import com.lans.sorting.dto.OptionsBean
import com.lans.sorting.utils.DateUtil
import com.lans.sorting.utils.T
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GoodsOptionsActivity : BaseActivity<ActivityGoodsOptionsBinding>() {
    lateinit var optionBean: OptionsBean

    override fun inflateBinding(): ActivityGoodsOptionsBinding =
        ActivityGoodsOptionsBinding.inflate(layoutInflater)

    override fun initParams() {
        optionBean = intent.getParcelableExtra("bean")!!
//        Log.i("lsg22","11:"+optionBean.toString())
    }

    @SuppressLint("CheckResult")
    override fun initView() {
        disToolbar()
        //进行初始化
        binding.tvBizdate.text = optionBean.bizDate?:DateUtil.getDate_ymd()
        binding.tvPath.text = optionBean.path?:"全部路线"
        binding.tvCustomer.text = optionBean.customerName?:"全部客户"
        binding.tvSortstate.text = optionBean.sortState?:"分拣状态"
        binding.tvBp.text = optionBean.bp?:"是否标品"








        //日期选择
        binding.tvBizdate.setOnClickListener {
           var bizDate =  optionBean.bizDate
            if (TextUtils.isEmpty(bizDate)){
                bizDate = DateUtil.getDate_ymd()
            }
            val date_arrays = bizDate!!.split("-")
            // 日期选择
            val datepicker = DatePickerDialog(
                this, { _, year, month, dayOfMonth ->
                    //选择了日期
                    var month_s = if (month + 1 < 10) "0${month + 1}" else "${month + 1}"
                    var day_s = if (dayOfMonth < 10) "0$dayOfMonth" else "$dayOfMonth"
                    val date = "$year-$month_s-$day_s"
                    optionBean.bizDate = date
                    binding.tvBizdate.text = date
                },
                date_arrays[0].toInt(), date_arrays[1].toInt() - 1, date_arrays[2].toInt()
            )
            datepicker.show()
        }
        //线路选择
        binding.tvPath.setOnClickListener {
            MaterialDialog(this).show {
                title(text = "请选择线路")
                listItems(items = list_path) { dialog, index, text ->
                    binding.tvPath.text = text
                    optionBean.path = text.toString()
                }

            }
        }
        //分拣状态选择
        binding.tvSortstate.setOnClickListener {
            MaterialDialog(this).show {
                title(text = "请选择分拣状态")
                listItems(items = listOf("全部状态","未开始","分拣中","已分拣")) { dialog, index, text ->
                    binding.tvSortstate.text = text
                    optionBean.sortState = text.toString()
                }

            }
        }
        //是否是标品
        binding.tvBp.setOnClickListener {
            MaterialDialog(this).show {
                title(text = "请选择")
                listItems(items = listOf("全部计量","标品","非标品")) { dialog, index, text ->
                    binding.tvBp.text = text
                    optionBean.bp = text.toString()
                }

            }
        }
        //客户选择
        binding.tvCustomer.setOnClickListener {
            MaterialDialog(this).show {
                title(text = "客户选择")
                input(hint = "请输入客户名称", allowEmpty = true) { materialDialog, charSequence ->
                    if (charSequence.toString().isEmpty()){
                        binding.tvCustomer.text = "全部客户"
                        optionBean.customerName = "全部客户"
                    }else{
                        binding.tvCustomer.text = charSequence.toString()
                        optionBean.customerName = charSequence.toString()
                    }


                }
            }
        }
        binding.btCancel.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.anim_in_top, R.anim.anim_out_bottom)
        }
        binding.btSure.setOnClickListener {
            val intent = Intent()
            intent.putExtra("bean", optionBean)
            setResult(RESULT_OK, intent)
            finish()
            overridePendingTransition(R.anim.anim_in_top, R.anim.anim_out_bottom)
        }
    }

    override fun initValue() {
        //1.获取路线
        requestPath()
    }

    private var  list_path: MutableList<String>? = mutableListOf()
    private fun requestPath() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val result = RetrofitUtil.getService().list_path()
                if (result.code == 200) {
                    list_path = result.data?.filter { !TextUtils.isEmpty(it.name) }?.map { it.name!! }?.toMutableList()
                    list_path!!.add(0,"全部路线")
                } else {
                    T.showSnackbarShort(binding.root, result.msg)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    T.showLong(ErrorMsgUtil.getErrorMsg(e).msg)
                }
            } finally {
               // loadingProgress.dismiss()
            }
        }
    }
}