package com.lans.sorting.viewmodel

import android.os.Build
import android.text.TextUtils
import android.view.View
import androidx.annotation.RequiresApi
import androidx.lifecycle.viewModelScope
import com.alibaba.fastjson.JSON
import com.lans.sorting.base.mvi.BaseMviViewModel
import com.lans.sorting.base.mvi.LoadingState
import com.lans.sorting.base.mvi.MainIntent
import com.lans.sorting.base.mvi.MainState
import com.lans.sorting.base.net.RetrofitUtil
import com.lans.sorting.bean.UserBean
import com.lans.sorting.config.KEY_USERBEAN
import com.lans.sorting.utils.PrefUtils
import com.lans.sorting.utils.T
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewmodel @Inject constructor() :
    BaseMviViewModel() {
    var account = MutableStateFlow("")
    var password = MutableStateFlow("")
    override fun handleUserIntent(intent: MainIntent) {

    }

//    @RequiresApi(Build.VERSION_CODES.O)
    fun login(v: View) {

        //bugly测试
//        CrashReport.testJavaCrash()
        if (TextUtils.isEmpty(account.value)) {
            T.showShort("账号不可为空!")
        } else if (TextUtils.isEmpty(password.value)) {
            T.showShort("密码不可为空!")
        } else {
            val user = UserBean()
            user.username = account.value
            user.password = password.value
            sendUiState { LoadingState(true) }
            viewModelScope.launch(handler) {
                //初始化--netService
                requestDataWithFlow(
                    request = { RetrofitUtil.getService().login(RetrofitUtil.buildRequestBodyByObj(user))},
                    successCallback = { it ->
                        //是否进行存储
                        val bean = UserBean().apply {
                            this.username = this@LoginViewmodel.account.value
                            this.password = this@LoginViewmodel.password.value
                            this.roles = it?.roles
                            this.accessToken = it?.accessToken?:""
                            this.appKey = it?.appKey
                            this.uid = it?.uid ?: -1L
                            this.nickname = it?.nickname ?: ""
                        }
                        val json = JSON.toJSONString(bean)
                        PrefUtils.getInstance().putString(KEY_USERBEAN, json)
                        //页面跳转
                        sendUiState { UserState.LoginSucc() }
                    })


            }
        }
    }
    sealed class UserState {
        class LoginSucc : MainState

    }

}