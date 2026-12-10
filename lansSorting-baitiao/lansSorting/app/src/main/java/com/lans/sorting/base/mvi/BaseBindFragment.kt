package com.lans.sorting.base.mvi

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.lans.sorting.BR
import java.lang.reflect.ParameterizedType

open class BaseBindFragment<VM : BaseMviViewModel,VB:ViewDataBinding>(@LayoutRes private val resId: Int) : Fragment() {
    lateinit var vm: VM
    protected  lateinit var binding:VB
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(inflater,resId,container,false)
        vm = ViewModelProvider(this)[getViewModelClass()]
        requireActivity().lifecycle.addObserver(vm)
        binding.lifecycleOwner = requireActivity()
        binding.setVariable(BR.vm, vm)
        return  binding.root
    }

    private fun getViewModelClass(): Class<VM> {
        val type = javaClass.genericSuperclass as ParameterizedType
        val clazz: Class<VM> = type.actualTypeArguments[0] as Class<VM>
        return clazz
    }
}