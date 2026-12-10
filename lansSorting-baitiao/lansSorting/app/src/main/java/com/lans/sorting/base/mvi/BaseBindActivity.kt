package com.lans.sorting.base.mvi

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams
import android.view.WindowManager
import android.widget.LinearLayout
import androidx.annotation.LayoutRes
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.ViewModelProvider
import com.jakewharton.rxbinding2.widget.RxTextView
import com.lans.sorting.BR
import com.lans.sorting.R
import com.lans.sorting.base.common.SuperActivity
import com.lans.sorting.databinding.ActivityBaseBinding
import com.lans.sorting.views.WaitingDialog
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import java.lang.reflect.ParameterizedType
import java.util.concurrent.TimeUnit

open class BaseBindActivity<VM : BaseMviViewModel, VB : ViewDataBinding>(@LayoutRes val resId: Int) :
    SuperActivity() {
    val loadingProgress  by lazy {
        WaitingDialog(this)
    }
    //    private val vm: LoginViewmodel by viewModels()
     lateinit var binding_base: ActivityBaseBinding
    lateinit var vm: VM
    lateinit var binding: VB
   private var dispose_et: Disposable? = null


    //    protected val binding: VB by lazy {
//        binding_base = DataBindingUtil.setContentView(this, R.layout.activity_base)
//        window.statusBarColor = ContextCompat.getColor(this,R.color.tool_bar)
//        initToolbar()
//        DataBindingUtil.inflate(layoutInflater, resId, binding_base.root as ViewGroup, true) as VB
//    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding_base = DataBindingUtil.setContentView(this, R.layout.activity_base)
        binding_base.lifecycleOwner = this
        window.statusBarColor = ContextCompat.getColor(this, R.color.tool_bar)

        initToolbar()
        binding = DataBindingUtil.inflate(
            layoutInflater,
            resId,
            binding_base.root as ViewGroup,
            true
        ) as VB
        val layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT,0,1.0f)
        binding.root.layoutParams = layoutParams
        vm = ViewModelProvider(this)[getViewModelClass()]
        lifecycle.addObserver(vm)
        binding.lifecycleOwner = this
        binding.setVariable(BR.vm, vm)

    }

    private fun initToolbar() {
        setSupportActionBar(binding_base.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding_base.title.setOnClickListener { finish() }
        binding_base.imgBack.setOnClickListener { finish() }
    }

    protected fun disToolbar() {
        binding_base.toolbar.visibility = View.GONE
    }

    protected fun disBack() {
        binding_base.imgBack.visibility = View.GONE
    }
    private var isTextWatcherReady = false
    protected  fun showSearchBar(hintText:CharSequence?=null,callback:(arg:String)->Unit){
        binding_base.llSearch.visibility = View.VISIBLE
        binding_base.etSearch.hint = hintText
        binding_base.tvDelete.setOnClickListener {
            binding_base.etSearch.text.clear()
        }
        //rxjava与edittext配合时的初始化陷阱----在刚开始订阅时候就会触发执行一次
        dispose_et =    RxTextView.textChanges(binding_base.etSearch)
            .skip(1)
            .debounce(600, TimeUnit.MILLISECONDS)
            .subscribeOn(AndroidSchedulers.mainThread())
//            .filter { it.toString().trim().isNotEmpty() }
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe {
                if (!isTextWatcherReady) { //第一次初始化
                    isTextWatcherReady = true
                    return@subscribe   // 第一次（进入页面/重建后）直接跳过
                }
                if (binding_base.etSearch.hasFocus()) {
                    callback(it.toString().trim())
                }
            }
    }
    protected  fun setimmersionBackgroundImage(){
        disToolbar()
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        // 状态栏字体设置为黑色----View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or  View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = Color.TRANSPARENT
    }
    fun setTitles(msg: CharSequence,submsg:CharSequence="",subListenter:(()->Unit)?=null, color: Int = R.color.white) {
        binding_base.title.takeIf { it.visibility == View.VISIBLE }?.apply {
            this.text = msg
            this.setTextColor(ContextCompat.getColor(this@BaseBindActivity, color))
        }
        binding_base.subtitle.takeIf { it.visibility == View.VISIBLE }?.apply {
            this.text = submsg
            this.setTextColor(ContextCompat.getColor(this@BaseBindActivity, color))
            setOnClickListener {
                subListenter?.let { it() }
            }
        }
    }
    fun changeSubTitles(msg:String){
        binding_base.subtitle.text = msg
    }

    private fun getViewModelClass(): Class<VM> {
        val type = javaClass.genericSuperclass as ParameterizedType
        val clazz: Class<VM> = type.actualTypeArguments[0] as Class<VM>
        return clazz
    }
    override fun onDestroy() {
        super.onDestroy()
        dispose_et?.dispose()
        binding_base.etSearch.setText("")
    }
}