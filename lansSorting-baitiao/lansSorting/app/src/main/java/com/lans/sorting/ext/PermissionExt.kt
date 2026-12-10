package com.lans.sorting.ext

import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

/**
 * granted:申请成功
 * denied: 被拒绝且未勾选不再询问
 * explained: 被拒绝且勾选不再询问
 */
inline fun Fragment.requestPermission2(
    permission: String,
    crossinline granted: (permission: String) -> Unit = {},
    crossinline denied: (permission: String) -> Unit = {},
    crossinline explained: (permission: String) -> Unit = {},
) {
    registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        when {
            it -> granted.invoke(permission)
            shouldShowRequestPermissionRationale(permission) -> denied.invoke(permission)
            else -> explained.invoke(permission)
        }
    }.launch(permission)
}

inline fun Fragment.requestPermissions2(
    vararg permissions: String,
    crossinline allGranted: () -> Unit = {},
    crossinline denied: (List<String>) -> Unit = {},
    crossinline explained: (List<String>) -> Unit
) {
    registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val deniedList = result.filter { !it.value }.map { it.key }
        when {
            deniedList.isNotEmpty() -> {
                val map =
                    deniedList.groupBy { if (shouldShowRequestPermissionRationale(it)) "DENIED" else "EXPLAINED" }
                map["DENIED"]?.let {
                    denied.invoke(it)
                }
                map["EXPLAINED"]?.let {
                    explained.invoke(it)
                }
            }
            else -> allGranted.invoke()
        }
    }.launch(permissions as Array<String>?)
}
/**
 * granted:申请成功
 * denied: 被拒绝且未勾选不再询问
 * explained: 被拒绝且勾选不再询问
 */
inline fun AppCompatActivity.requestPermission2(
    permission: String,
    crossinline granted: (permission: String) -> Unit = {},
    crossinline denied: (permission: String) -> Unit = {},
    crossinline explained: (permission: String) -> Unit = {},
) {
    registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        when {
            it -> granted.invoke(permission)
            shouldShowRequestPermissionRationale(permission) -> denied.invoke(permission)
            else -> explained.invoke(permission)
        }
    }.launch(permission)
}
inline fun AppCompatActivity.requestPermissions1(
     permission: String,
    crossinline allGranted: () -> Unit = {},
    crossinline denied: (String) -> Unit = {},
    crossinline explained: (String) -> Unit
) {
    registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGrand ->
         if (isGrand){
             allGranted.invoke()
         }else{
             if (shouldShowRequestPermissionRationale(permission)){
                 denied.invoke(permission)
             }else{
                 explained.invoke(permission)

             }
         }
    }.launch(permission)
}
inline fun AppCompatActivity.requestPermissions2(
    vararg permissions: String,
    crossinline allGranted: () -> Unit = {},
    crossinline denied: (List<String>) -> Unit = {},
    crossinline explained: (List<String>) -> Unit
) {
    registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        result.forEach { key, value ->
            Log.i("lsg","key:$key ; value: $value")

        }
        val deniedList = result.filter { !it.value }.map { it.key }
        when {
            deniedList.isNotEmpty() -> {
                val map =
                    deniedList.groupBy { if (shouldShowRequestPermissionRationale(it)) "DENIED" else "EXPLAINED" }
                map["DENIED"]?.let {
                    denied.invoke(it)
                }
                map["EXPLAINED"]?.let {
                    explained.invoke(it)
                }
            }
            else -> allGranted.invoke()
        }
    }.launch(permissions as Array<String>?)
}
inline fun AppCompatActivity.requestPermissions22(
     permissions: Array<String>,
    crossinline allGranted: () -> Unit = {},
    crossinline denied: (List<String>) -> Unit = {},
    crossinline explained: (List<String>) -> Unit
) {

    registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val deniedList = result.filter { !it.value }.map { it.key }
        when {
            deniedList.isNotEmpty() -> {
                val map =
                    deniedList.groupBy { if (shouldShowRequestPermissionRationale(it)) "DENIED" else "EXPLAINED" }
                map["DENIED"]?.let {
                    denied.invoke(it)
                }
                map["EXPLAINED"]?.let {
                    explained.invoke(it)
                }
            }
            else -> allGranted.invoke()
        }
    }.launch(permissions as Array<String>?)
}