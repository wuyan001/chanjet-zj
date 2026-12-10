package com.lans.sorting.base.mvi

import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.LayoutRes
import androidx.databinding.ViewDataBinding
import kotlinx.coroutines.flow.Flow

abstract class BaseMviActivity<VM:BaseMviViewModel,VDB:ViewDataBinding>(@LayoutRes resId:Int) : BaseBindActivity<VM,VDB>(resId) {
    private val baseMviUi by lazy { BaseMviUi(this,this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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


  protected  val launch = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){

    }



}