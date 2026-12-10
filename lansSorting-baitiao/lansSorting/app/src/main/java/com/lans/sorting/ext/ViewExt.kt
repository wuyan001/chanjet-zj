package com.lans.sorting.ext

import android.view.View

fun View.setOnDebounceClickListener(interval: Long = 1000, action: (View) -> Unit) {
    var lastClickTIme = 0L
    setOnClickListener {
        //点击后触发这里内容
        if (System.currentTimeMillis() - lastClickTIme > interval) {
            lastClickTIme = System.currentTimeMillis()
            action(it)//it指的是view---再外传出去
        }
    }
}