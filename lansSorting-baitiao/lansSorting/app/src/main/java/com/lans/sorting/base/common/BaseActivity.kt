package com.lans.sorting.base.common;

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import androidx.databinding.ViewDataBinding
import com.jakewharton.rxbinding2.view.RxView
import com.jakewharton.rxbinding2.widget.RxTextView
import com.lans.sorting.R
import com.lans.sorting.databinding.ActivityBaseBinding
import com.lans.sorting.views.WaitingDialog
import io.reactivex.BackpressureStrategy
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import java.util.concurrent.TimeUnit

abstract class BaseActivity<VB : ViewDataBinding> : SuperActivity() {
    protected lateinit var binding_fu: ActivityBaseBinding
    lateinit var binding: VB
    val loadingProgress by lazy {
        WaitingDialog(this)
    }

    var dispose_et: Disposable? = null

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initParams()
        binding_fu = ActivityBaseBinding.inflate(layoutInflater)
        binding = inflateBinding()
        binding_fu.rootLayout.addView(
            binding.root,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        super.setContentView(binding_fu.root)
        initToolbar()
        window.statusBarColor = ContextCompat.getColor(this, R.color.tool_bar)
        initView()
        initValue()

    }
    private var isTextWatcherReady = false
    protected fun showSearchBar(hintText: CharSequence? = null, callback: (arg: String) -> Unit) {
        binding_fu.llSearch.visibility = View.VISIBLE
        binding_fu.etSearch.hint = hintText
        binding_fu.tvDelete.setOnClickListener {
            binding_fu.etSearch.text.clear()
        }
        dispose_et = RxTextView.textChanges(binding_fu.etSearch)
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

                //从下级页面返回时，EditText 有时会重新获得焦点,所以这个方案不是绝对可靠，建议优先用标志位方案。
                if (binding_fu.etSearch.hasFocus()) {
                    callback(it.toString().trim())
                }
//                callback(it.toString().trim())
            }
    }

    fun setTitles(msg: CharSequence, color: Int = R.color.white) {
        binding_fu.title.takeIf { it.visibility == View.VISIBLE }?.apply {
            this.text = msg
            this.setTextColor(ContextCompat.getColor(this@BaseActivity, color))
        }
    }

    fun showToolBarLogo() {
        binding_fu.imgLeft.visibility = View.VISIBLE
    }

    protected fun disToolbar() {
        binding_fu.toolbar.visibility = View.GONE
    }

    protected fun disBack() {
        binding_fu.imgBack.visibility = View.GONE
        binding_fu.title.setOnClickListener { }
    }

    private fun initToolbar() {
        binding_fu.toolbar.let {
            setSupportActionBar(it)
            // it.setBackgroundColor(ContextCompat.getColor(this,R.color.tool_bar))
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(false)
        supportActionBar?.setDisplayShowTitleEnabled(false)


        binding_fu.imgBack.setOnClickListener { finish() }
        binding_fu.title.setOnClickListener { finish() }


    }

    abstract fun inflateBinding(): VB

    abstract fun initParams()
    abstract fun initView()
    abstract fun initValue()

    override fun onDestroy() {
        super.onDestroy()
        dispose_et?.dispose()
    }

    override fun onRestart() {
        super.onRestart()
        binding_fu.etSearch.setText("")
    }
}


































