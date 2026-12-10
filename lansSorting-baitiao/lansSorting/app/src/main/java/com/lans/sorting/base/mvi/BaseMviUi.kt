package com.lans.sorting.base.mvi

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.lans.sorting.utils.T
import com.lans.sorting.views.WaitingDialog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class BaseMviUi  (private val context:Context,private  val lifecycleOwner: LifecycleOwner) {
   val loadingProgress by lazy { WaitingDialog(context) }
    ////主要区分---back后,再次回到当前页面--是否触发此处
    //处理页面所有UIState--业务逻辑----可以有网络(网络请求前手动发送sendUi)
      fun stateFlowHandle(flow: Flow<MainState>, block:(state: MainState) -> Unit){
         lifecycleOwner.lifecycleScope.launch {
             lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED){
                 flow.collect{
                     when (it) {
                         is InitState ->{}
                         is LoadingState ->{
                            if (it.show) loadingProgress.show() else loadingProgress.dismiss()
                         }
                         is LoadErrorState ->{
                             loadingProgress.dismiss()
                             Log.i("lsg","error::"+it.error)
                             T.showShort(it.error)
                         }
                         is FinishActivityState ->{
                             (context as Activity).finish()
                         }
                         else -> { //自定义状态
                             block(it)
                             loadingProgress.dismiss()
                         }
                     }
                 }
             }
         }
      }




}