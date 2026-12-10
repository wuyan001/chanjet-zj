package com.lans.sorting.activity

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.text.TextUtils
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.FrameLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.lifecycle.lifecycleScope
import com.alibaba.fastjson.JSON
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.lans.sorting.R
import com.lans.sorting.TransitionAnima
import com.lans.sorting.adapters.AdapterCustomer
import com.lans.sorting.base.common.BaseActivity
import com.lans.sorting.base.net.ErrorMsgUtil
import com.lans.sorting.base.net.RetrofitUtil
import com.lans.sorting.bean.GoodsSaleCollectBean
import com.lans.sorting.bean.OrderSaleBean
import com.lans.sorting.config.KEY_BASEURL_TYPE
import com.lans.sorting.config.settingvalue_orderdate_default
import com.lans.sorting.databinding.ActivityCustomerListBinding
import com.lans.sorting.dto.OptionsBean
import com.lans.sorting.helper.SpaceItemDecoration_gridlayout
import com.lans.sorting.utils.DateUtil
import com.lans.sorting.utils.PrefUtils
import com.lans.sorting.utils.T
import kotlinx.coroutines.launch

class CustomerListActivity : BaseActivity<ActivityCustomerListBinding>() {

    lateinit var  adapter:AdapterCustomer
    private lateinit var query_date:String
    private var list_data = listOf<OrderSaleBean>()

    lateinit var options:OptionsBean


    /**空布局只显示一列:因为recycleview为gridlayoutmanager,默认空布局的宽度就是gridlayout的一列的宽度*/
    private val emptyView: View by lazy {
        layoutInflater.inflate(R.layout.statelayout_empty,FrameLayout(this),false)
    }
    override fun inflateBinding(): ActivityCustomerListBinding  = ActivityCustomerListBinding.inflate(layoutInflater)
    override fun initTransitionAnimat() = setTranstionAnima(TransitionAnima.FADE, 1000)
    var needReStart = true //当从搜索页返回时,不需要onRestart来刷新

    @RequiresApi(Build.VERSION_CODES.O)
    override fun initParams() {
        if (settingvalue_orderdate_default == 0 ){//昨天
            query_date = DateUtil.getDate_ymd_yestody()
        }else if (settingvalue_orderdate_default == 1){//今天
            query_date = DateUtil.getDate_ymd()
        }else if (settingvalue_orderdate_default == 2){//所有未完成的单据
            query_date = ""
        }
         options = OptionsBean().apply {
            bizDate = query_date
        }

    }

    override fun initView() {
        setTitles("客户分拣")
        showSearchBar("请输入客户名称") { etText ->
            if (TextUtils.isEmpty(etText)) {
                adapter.submitList(list_data)
            } else {
                val newlist = list_data.filter { it.soldToCustName?.contains(etText) ?: false }
                adapter.submitList(newlist)
            }
        }


        adapter = AdapterCustomer().apply {
            isStateViewEnable = true
            isUseStateViewSize = true
        }
//        binding.rec.layoutManager = StaggeredGridLayoutManager(4,StaggeredGridLayoutManager.VERTICAL)
        binding.rec.addItemDecoration(SpaceItemDecoration_gridlayout(30,4))
        binding.rec.adapter = adapter

        adapter.setOnItemClickListener{_,v,position->
            val   order = adapter.getItem(position)!!
//            if (TextUtils.isEmpty(order.pathName)) {
//                T.showSnackbarShort(v,"请先设置路线")
//                return@setOnItemClickListener
//            }
            val intent = Intent(this@CustomerListActivity,CustomerGoodsWeightActivity::class.java)
            intent.putExtra("orderId",order.id)
            intent.putExtra("custName",order.soldToCustName)
            startActivity(intent)


        }





        binding.swp.setOnRefreshListener {
            requestOrder(true)
        }

    }

    override fun initValue() {
        requestOrder(true)

    }

    override fun onRestart() {
        super.onRestart()
        if (needReStart){
            requestOrder()
        }
    }



    private fun requestOrder(refreshRemote:Boolean = false) {
        lifecycleScope.launch {
            loadingProgress.show()
            adapter.submitList(null) //为使用emptyview,每次请求前,需将其设置为null才可以
            needReStart = true//在此处复位
            try {
                val result =
                    RetrofitUtil.getService().list_order_customer(refreshRemote,RetrofitUtil.buildRequestBodyByObj( options))
                T.showSnackbarShort(binding.root, result.msg)
                if (result.code == 200) {
                    if (result.data!!.isEmpty()){
                        adapter.stateView = emptyView
                    }else{
                        adapter.submitList(result.data)
                    }
                    list_data = result.data!!
                } else {
                    T.showSnackbarShort(binding.root, result.msg?:"")
                }
            } catch (e: Exception) {
                T.showLong(ErrorMsgUtil.getErrorMsg(e).msg)
            } finally {
                loadingProgress.dismiss()
                binding.swp.isRefreshing = false
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_select, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_select) {
            startPageToOptions()
        }
        return true
    }
    val launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
        if (it.resultCode == Activity.RESULT_OK){
            options =  it.data!!.getParcelableExtra<OptionsBean>("bean")!!
//            Log.i("lsg22","22:"+options.toString())
            requestOrder() //重新请求单据

        }

    }

    private fun startPageToOptions() {
        needReStart = false
        val intent = Intent(this,CustomerOptionsActivity::class.java)
        intent.putExtra("bean",options)
        launcher.launch(intent)
        overridePendingTransition(R.anim.anim_in_top, R.anim.anim_out_bottom)
    }
}
































