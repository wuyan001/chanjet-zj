package com.lans.sorting.base.common;

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.transition.Fade
import android.transition.Slide
import android.transition.Visibility
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.Window
import android.view.animation.AccelerateInterpolator
import android.view.animation.BounceInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.lans.sorting.R
import com.lans.sorting.TransitionAnima

open class SuperActivity: AppCompatActivity(), EditTextIntractor.IKeyBoardVisibleListener {

    val editTextIntractor by lazy {
        EditTextIntractor().apply {
            addOnSoftKeyBoardVisibleListener(this@SuperActivity,this@SuperActivity)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initTransitionAnimat()
    }


    //防抖动---防止启动多个activity---startActivity也会走到这里
    private  var clickable = true
    override fun startActivityForResult(intent: Intent, requestCode: Int, options: Bundle?) {
        if (clickable){
            clickable = false
            super.startActivityForResult(intent, requestCode, options)
        }

    }
    override fun onResume() {
        super.onResume()
        clickable = true
//        window.decorView.systemUiVisibility =  View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
    }
    /**
     * 点击外部软件盘消失
     */
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        if (ev.action == MotionEvent.ACTION_DOWN) {
            val v = currentFocus
            if (editTextIntractor.isShouldHideInput(v, ev)) {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(v!!.windowToken, 0)
//                return true //可决断键盘隐藏后,还是否需要传递事件
            }
            return super.dispatchTouchEvent(ev)
        }
        return if (window.superDispatchTouchEvent(ev)) {
            true
        } else onTouchEvent(ev)
    }

    override fun onSoftKeyBoardVisible(visible: Boolean, windowBottom: Int) {
        val v = currentFocus
        if (v is EditText){
            v.isCursorVisible = visible
        }
    }

  protected   fun setTranstionAnima(type:TransitionAnima?=null,durations:Long=100){
        if (type ==null) return
//        window.requestFeature(Window.FEATURE_CONTENT_TRANSITIONS)
        window.requestFeature(Window.FEATURE_ACTIVITY_TRANSITIONS)
        var  transition_in: Visibility?=null
        var  transition_out: Visibility?=null
        when(type){
             TransitionAnima.SLIDE ->{
                transition_in  = Slide().apply {
                    this.mode = Visibility.MODE_IN
//                    this.duration = durations
                    this.slideEdge = Gravity.LEFT
                }
                transition_out = Slide().apply {
                    this.mode = Visibility.MODE_OUT
                    this.slideEdge = Gravity.LEFT
                }
            }
            TransitionAnima.FADE ->{
                transition_in  = Fade(Fade.IN).apply {
//                    this.duration = durations
                }
                transition_out = Fade(Fade.OUT).apply {
                }
            }
            TransitionAnima.TOP_BOTTOM ->{ //从上到下
                transition_in  = Slide().apply {
                    this.mode = Visibility.MODE_IN
                    duration = 400
                    this.interpolator =DecelerateInterpolator ()
                    this.slideEdge = Gravity.TOP
                    this.excludeTarget(R.id.toolbar, true)    // 排除toolbar
                    this.excludeTarget(android.R.id.statusBarBackground, true)    // 排除状态栏
                    this.excludeTarget(android.R.id.navigationBarBackground, true) //排除导航栏
                }
                transition_out = Slide().apply {
                    this.mode = Visibility.MODE_OUT
                    duration = 300
                    this.interpolator =DecelerateInterpolator ()
                    this.slideEdge = Gravity.TOP
                    excludeTarget(android.R.id.inputExtractEditText, true) //排除输入法

                    this.excludeTarget(android.R.id.statusBarBackground, true)    // 排除状态栏
                    this.excludeTarget(R.id.toolbar, true)    // 排除toolbar
                    this.excludeTarget(android.R.id.navigationBarBackground, true) //排除导航栏
                }
            }
        }

        window.enterTransition = transition_in
        window.returnTransition = transition_out
    }
    open  fun initTransitionAnimat() {}

}