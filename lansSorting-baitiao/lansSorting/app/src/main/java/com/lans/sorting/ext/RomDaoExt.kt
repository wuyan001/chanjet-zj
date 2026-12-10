package com.lans.sorting.ext

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.lans.sorting.dao.BaseDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


fun <T> BaseDao<T>.async(lifecycleOwner: LifecycleOwner) = lifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {

}