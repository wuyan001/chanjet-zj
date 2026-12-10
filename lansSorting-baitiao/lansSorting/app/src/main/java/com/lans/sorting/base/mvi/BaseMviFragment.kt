package com.lans.sorting.base.mvi

import android.os.Bundle
import android.view.View
import androidx.annotation.LayoutRes
import androidx.databinding.ViewDataBinding
import kotlinx.coroutines.flow.Flow

abstract class BaseMviFragment<VM:BaseMviViewModel,VDB: ViewDataBinding>(@LayoutRes resId:Int) :BaseBindFragment<VM,VDB>(resId){
    private val baseMviUi by lazy { BaseMviUi(requireContext(),this) }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initObserver()
        initBiz()
    }
    abstract  fun initView()
    abstract  fun initObserver()
    abstract  fun initBiz()
    //订阅状态
    protected  fun stateFlowHandle(flow: Flow<MainState>, block:(state:MainState) -> Unit){
        baseMviUi.stateFlowHandle(flow,block)
    }

}