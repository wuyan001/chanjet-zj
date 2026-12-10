package com.lans.sorting.activity

import android.annotation.SuppressLint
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
import com.afollestad.materialdialogs.MaterialDialog
import com.afollestad.materialdialogs.list.listItems
import com.afollestad.materialdialogs.list.listItemsSingleChoice
import com.lans.sorting.R
import com.lans.sorting.adapters.AdapterGoodsCollect
import com.lans.sorting.base.common.BaseActivity
import com.lans.sorting.base.net.ErrorMsgUtil
import com.lans.sorting.base.net.RetrofitUtil
import com.lans.sorting.bean.GoodsSaleCollectBean
import com.lans.sorting.config.settingvalue_orderdate_default
import com.lans.sorting.databinding.ActivityGoodsListBinding
import com.lans.sorting.dto.OptionsBean
import com.lans.sorting.helper.SpaceItemDecoration_gridlayout
import com.lans.sorting.utils.DateUtil
import com.lans.sorting.utils.T
import kotlinx.coroutines.launch

class GoodsListActivity : BaseActivity<ActivityGoodsListBinding>() {

    lateinit var adapter: AdapterGoodsCollect
    private lateinit var query_date: String
    private var list_data = listOf<GoodsSaleCollectBean>()
    lateinit var options: OptionsBean
    var option_category = "全部类别"
    var option_storage = "全部仓库"

    /**空布局只显示一列:因为recycleview为gridlayoutmanager,默认空布局的宽度就是gridlayout的一列的宽度*/
    private val emptyView: View by lazy {
        layoutInflater.inflate(R.layout.statelayout_empty, FrameLayout(this), false)
    }
//    override fun initTransitionAnimat() = setTranstionAnima(TransitionAnima.FADE, 1000)

    override fun inflateBinding(): ActivityGoodsListBinding =
        ActivityGoodsListBinding.inflate(layoutInflater)

    var needReStart = true //当从搜索页返回时,不需要onRestart来刷新

    @RequiresApi(Build.VERSION_CODES.O)
    override fun initParams() {
        if (settingvalue_orderdate_default == 0) {//昨天
            query_date = DateUtil.getDate_ymd_yestody()
        } else if (settingvalue_orderdate_default == 1) {//今天
            query_date = DateUtil.getDate_ymd()
        } else if (settingvalue_orderdate_default == 2) {//所有未完成的单据
            query_date = ""
        }
        options = OptionsBean().apply {
            bizDate = query_date
        }
    }

    override fun initView() {
        setTitles("货品分拣")
        showSearchBar("请输入货品名称或简拼") { etText ->
            option_category = "全部类别"
            option_storage = "全部仓库"
            if (TextUtils.isEmpty(etText)) {
                adapter.submitList(list_data)
            } else {
                val newlist = list_data.filter {
                    it.productName?.contains(etText) ?: false || it.jp?.contains(etText.uppercase()) ?: false
                }
                adapter.submitList(newlist)
            }
        }


        adapter = AdapterGoodsCollect().apply {
            isStateViewEnable = true
            isUseStateViewSize = true
        }


        binding.rec.addItemDecoration(SpaceItemDecoration_gridlayout(30, 4))
        binding.rec.adapter = adapter

        adapter.setOnItemClickListener { _, _, position ->
            val pojo = adapter.getItem(position)!!
            pojo.query_date = query_date
            val intent = Intent(this@GoodsListActivity, GoodsCustomerWeightActivity::class.java)
//            val intent = Intent(this@GoodsListActivity, TestActivity::class.java)
            intent.putExtra("bean", pojo)
//            val bundle = ActivityOptions.makeSceneTransitionAnimation(this).toBundle()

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
        if (needReStart) {
            requestOrder()
        }
    }

    private fun requestOrder(refreshRemote: Boolean = false) {
        lifecycleScope.launch {
//            delay(100)
            loadingProgress.show()
            adapter.submitList(null) //为使用emptyview,每次请求前,需将其设置为null才可以
            needReStart = true//在此处复位
            try {
                val result =
                    RetrofitUtil.getService()
                        .list_goods_collect(
                            refreshRemote,
                            RetrofitUtil.buildRequestBodyByObj(options)
                        )
                T.showSnackbarShort(binding.root, result.msg)
                if (result.code == 200) {
                    list_data = result.data!! //存起来
                    if (result.data!!.isEmpty()) {
                        adapter.stateView = emptyView
                    } else {
                        if (option_category == "全部类别" && option_storage == "全部仓库") {
                            adapter.submitList(result.data)
                        } else {
                            if (option_category != "全部类别") {
                                filterByCategory(option_category)
                            }
                            if (option_storage != "全部仓库") {
                                filterByStorage(option_storage)
                            }
                        }


                    }
                } else {
                    T.showSnackbarShort(binding.root, result.msg)
                }
            } catch (e: Exception) {
                //此处不用弹出错误信息---拦截器中弹出了
//                T.showLong(ErrorMsgUtil.getErrorMsg(e).msg)
            } finally {
                loadingProgress.dismiss()
                binding.swp.isRefreshing = false
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_select_2, menu)
        return true
    }

    @SuppressLint("CheckResult")
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_select) {
            startPageToOptions()
        } else if (item.itemId == R.id.action_select_category) {
            var list_all_category = list_data
//                .map { it.goodsCategory ?: "未知类别" }
                .map { it.goodsCategory?.takeIf { s -> s.isNotBlank() } ?: "未知类别" }
                .distinct().toMutableList()
            list_all_category.add(0, "全部类别")
//            MaterialDialog(this).show {
//                title(text = "选择类别")
//                listItems(items = list_all_category) { dialog, index, text ->
//                    option_category = text.toString()
//                    filterByCategory(option_category)
//                }
//            }
            val initSelectPosition = list_all_category.indexOf(option_category)

            MaterialDialog(this).show {
                title(text = "选择类别")
                listItemsSingleChoice(
                    items = list_all_category,
                    initialSelection = initSelectPosition
                ) { dialog, index, text ->
                    option_category = text.toString()
                    filterByCategory(option_category)
                }
            }
        } else if (item.itemId == R.id.action_select_storage) {
            val list_all_warehouse = list_data
                .map { it.warehouseName?.takeIf { s -> s.isNotBlank() } ?: "未知仓库" }
                .distinct().toMutableList()
            list_all_warehouse.add(0, "全部仓库")


//            MaterialDialog(this).show {
//                title(text = "选择仓库")
//                listItems(items = list_all_warehouse) { dialog, index, text ->
//                    option_storage = text.toString()
//                    filterByStorage(option_storage)
//                }
//            }
            val initSelectPosition = list_all_warehouse.indexOf(option_storage)
            MaterialDialog(this).show {
                title(text = "选择仓库")
                listItemsSingleChoice(
                    items = list_all_warehouse,
                    initialSelection = initSelectPosition
                ) { dialog, index, text ->
                    option_storage = text.toString()
                    filterByStorage(option_storage)
                }
            }
        }
        return true
    }

    private fun filterByStorage(text: CharSequence) {
        if (text.toString() == "全部仓库") {
            adapter.submitList(list_data)
        } else if (text.toString() == "未知仓库") {
            val list_result = list_data.filter { it.warehouseName.isNullOrEmpty() }.toList()
            adapter.submitList(list_result)
        } else {
            val list_result = list_data.filter { it.warehouseName == text.toString() }.toList()
            adapter.submitList(list_result)
        }
    }

    private fun filterByCategory(text: String) {
        if (text == "全部类别") {
            adapter.submitList(list_data)
        } else if (text == "未知类别") {
            val list_result = list_data.filter { it.goodsCategory.isNullOrEmpty() }.toList()
            adapter.submitList(list_result)
        } else {
            val list_result = list_data.filter { it.goodsCategory == text }.toList()
            adapter.submitList(list_result)
        }
    }

    val launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) {
            options = it.data!!.getParcelableExtra<OptionsBean>("bean")!!
//            Log.i("lsg22","22:"+options.toString())
            //onRestart比此处先执行,所以此处不能使用onRestart
            requestOrder() //重新请求单据
        }

    }

    private fun startPageToOptions() {
        needReStart = false
        val intent = Intent(this, GoodsOptionsActivity::class.java)
        intent.putExtra("bean", options)
        launcher.launch(intent)
        overridePendingTransition(R.anim.anim_in_top, R.anim.anim_out_bottom)
    }
}
































