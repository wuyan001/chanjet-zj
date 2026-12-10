package com.lans.sorting.base.common

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import com.lans.sorting.base.mvi.BaseBindActivity
import com.lans.sorting.views.WaitingDialog

open abstract class BaseFragment<VB : ViewDataBinding>(@LayoutRes val layoutId: Int) : Fragment() {
    lateinit var loadingProgress: WaitingDialog
    protected lateinit var binding: VB
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(inflater, layoutId, container, false)
        binding.lifecycleOwner = requireActivity()
        initParams()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadingProgress = when (requireActivity()) {
            is BaseActivity<*> -> (requireActivity() as BaseActivity<*>).loadingProgress
            else -> WaitingDialog(requireContext())
        }
        initView()
        initValue()

    }

    protected fun setTitles(msg: String) {
        when (requireActivity()) {
            is BaseActivity<*> -> (requireActivity() as BaseActivity<*>).setTitles(msg)
            is BaseBindActivity<*,*> -> (requireActivity() as BaseBindActivity<*,*>).setTitles(msg)
            else -> {}
        }
    }

    abstract fun initParams()
    abstract fun initView()
    abstract fun initValue()

}