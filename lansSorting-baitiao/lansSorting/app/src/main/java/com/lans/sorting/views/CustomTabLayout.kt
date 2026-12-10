package com.lans.sorting.views

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.children
import com.lans.sorting.R

class CustomTabLayout @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : LinearLayout(context,attrs,defStyleAttr) {
    init {
        orientation = HORIZONTAL
    }

    override fun onFinishInflate() {
        super.onFinishInflate()
        initListenter()
    }
    private fun initListenter(){
         children.forEachIndexed { index, view ->
             if (view is TextView){
                 view.setOnClickListener { selectTab(index) }
             }
         }
        selectTab(0)
    }
//    fun addTabs(list:List<String>){
//        list.forEach {title->
//            val tabView = TextView(context).apply {
//                text = title
//                textSize = 18f
//                setPadding(10, 10, 10, 10)
//                setOnClickListener { selectTab(title) }
//            }
//            addView(tabView)
//        }
//    }
   private fun selectTab(index_select: Int) {
        children.forEachIndexed { index, view ->
            if (view is TextView){
                view.isSelected = index_select == index
                if (view.isSelected){
                    view.setTextColor(ContextCompat.getColor(context,R.color.red))
                    callBack?.invoke(index)
                }else{
                    view.setTextColor(ContextCompat.getColor(context,R.color.grey_dark))
                }
            }
        }
      invalidate()
    }
    private var callBack: ((Int) -> Unit)? = null
    fun callBack(callBack2: (Int) -> Unit){
        callBack = callBack2
    }

}