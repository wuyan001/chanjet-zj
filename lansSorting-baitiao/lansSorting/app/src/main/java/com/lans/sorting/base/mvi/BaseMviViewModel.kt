package com.lans.sorting.base.mvi

import android.util.Log
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lans.sorting.base.net.BaseResult
import com.lans.sorting.base.net.ErrorMsgUtil
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

abstract class BaseMviViewModel : ViewModel(), LifecycleObserver {
    private val _uiStateFlow by lazy { MutableStateFlow(initUiState()) }
    val uiStateFlow: StateFlow<MainState> = _uiStateFlow.asStateFlow()

    private val _userIntent = MutableSharedFlow<MainIntent>()
    private val userIntent = _userIntent.asSharedFlow()

    //网络异常处理类---协程使用--捕获retrofit异常
    protected val handler = CoroutineExceptionHandler { _, throwable ->
        val errorMsg = ErrorMsgUtil.getErrorMsg(throwable)
        sendUiState { LoadErrorState(errorMsg.msg) }
    }

    init {
        viewModelScope.launch {
            userIntent.distinctUntilChanged().collect {
                handleUserIntent(it)
            }
        }
    }

    protected open fun initUiState(): MainState {
        return InitState()
    }

    abstract fun handleUserIntent(intent: MainIntent)

    protected fun sendUiState(block: MainState.() -> MainState) {
        _uiStateFlow.update { _uiStateFlow.value.block() }
    }

    open fun dispatch(intent: MainIntent) {
        viewModelScope.launch {
            _userIntent.emit(intent)
        }
    }

    //网络请求已完成---这里是业务逻辑的执行与捕获
    protected fun <T : Any> requestDataWithFlow(
        request: suspend () -> BaseResult<T?>,
        successCallback: (T?) -> Unit,
        failCallback: suspend (String,Int?) -> Unit = { errMsg,_  -> sendUiState { LoadErrorState(errMsg) } }
    ) {
        viewModelScope.launch {
            flow {
                emit(request())
            }
                .onStart {
                    sendUiState { LoadingState(true) }
                }
                .flowOn(Dispatchers.Default)
                .catch {
//                    failCallback(if (it.message.isNullOrEmpty()) "发生错误" else it.message!!)
                    failCallback(ErrorMsgUtil.getErrorMsg(it).msg,500)
                }
                .onCompletion {
//                       sendUiState { LoadingState(false) } //stateflow会过滤掉中间状态
                }
                .flowOn(Dispatchers.Main)
                .collect {
                    sendUiState { LoadingState(false) } //去除加载
                    when (it.code) {
                        200, 201 -> {
                            successCallback(it.data)
                        }
                        401 -> {
                            sendUiState { LoadErrorState(it.msg ?: "认证失败,请重新登录") }
                        }
                        else -> { //网络请求回的数据格式不对---会触发这里回调
                            failCallback(if (it.msg.isEmpty()) "服务端发生未知错误" else it.msg,it.code)
                        }
                    }
                }
        }


    }
}





























