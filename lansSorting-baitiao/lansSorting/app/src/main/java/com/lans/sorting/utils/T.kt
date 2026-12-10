package com.lans.sorting.utils;


import android.app.Activity
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar
import com.lans.sorting.MainApp
import com.lans.sorting.base.common.BaseActivity

/**
 * Toast统一管理类
 */

object T {
    // Toast
    private var toast: Toast? = null

    /**
     * 短时间显示Toast
     *
     * @param message
     */
    fun showShort(message: CharSequence?) {
        if (message.isNullOrBlank()){
            return
        }
        if (null == toast) {
            toast =
                Toast.makeText(MainApp.context, message, Toast.LENGTH_SHORT)
        } else {
            toast!!.setText(message)
        }
        toast!!.show()
    }

    @JvmStatic
    fun showShortCenter(message: CharSequence?) {
        if (message.isNullOrBlank()){
             return
        }
        if (null == toast) {
            toast =
                Toast.makeText(MainApp.context, message, Toast.LENGTH_SHORT)
        } else {
            toast!!.setText(message)
        }
        toast!!.setGravity(Gravity.CENTER, 0, 0)
        toast!!.show()
    }
    @JvmStatic
    fun showSnackbarShort(v: View,message: String?) {
        if (TextUtils.isEmpty(message)){
            return
        }
        Snackbar.make(v, message!!, Snackbar.LENGTH_SHORT).show()

    }
    @JvmStatic
    fun showLongCenter(message: CharSequence?) {
        if (message.isNullOrBlank()){
            return
        }
        if (null == toast) {
            toast =
                Toast.makeText(MainApp.context, message, Toast.LENGTH_LONG)
        } else {
            toast!!.setText(message)
        }
        toast!!.setGravity(Gravity.CENTER, 0, 0)
        toast!!.show()
    }

    @JvmStatic
    fun showShortCenter_long(message: CharSequence?) {
        if (message.isNullOrBlank()){
            return
        }
        if (null == toast) {
            toast =
                Toast.makeText(MainApp.context, message, Toast.LENGTH_LONG)
        } else {
            toast!!.setText(message)
        }
        toast!!.setGravity(Gravity.CENTER, 0, 0)
        toast!!.show()
    }
    fun showLong(messageRes: Int) {
        showLong(MainApp.context.getString(messageRes))
    }

    /**
     * 长时间显示Toast
     *
     * @param message
     */
    fun showLong(message: CharSequence?) {
        if (message.isNullOrBlank()){
            return
        }
        if (null == toast) {
            toast =
                Toast.makeText(MainApp.context, message, Toast.LENGTH_LONG)
        } else {
            toast!!.setText(message)
        }
        toast!!.show()
    }

    /**
     * Hide the toast, if any.
     */
    fun hideToast() {
        if (null != toast) {
            toast!!.cancel()
        }
    }
}