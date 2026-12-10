package com.lans.sorting.activity

import android.view.Menu
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.lans.sorting.R
import com.lans.sorting.adapters.VpSettingAdapter
import com.lans.sorting.base.common.BaseActivity
import com.lans.sorting.base.updateversion.UpdateInteractor
import com.lans.sorting.databinding.ActivitySettingBinding
import com.lans.sorting.fragments.CommonSettingFragment
import com.lans.sorting.fragments.PrintLableFragment
import com.lans.sorting.fragments.SystemSettingFragment

class SettingActivity : BaseActivity<ActivitySettingBinding>() {
    val list_frgments = listOf(CommonSettingFragment(), SystemSettingFragment(),PrintLableFragment())
    val titles = arrayOf("常规设置", "打印机设置","打印标签设置")
    override fun inflateBinding(): ActivitySettingBinding {
        return ActivitySettingBinding.inflate(layoutInflater)
    }
    override fun initParams() {
    }
    override fun initView() {
        setTitles("系统设置")
        val adapter = VpSettingAdapter(this, list_frgments)
        binding.vp.isUserInputEnabled = false
        binding.vp.adapter = adapter
        TabLayoutMediator(binding.tablayout,binding.vp){tab, position ->
            tab.text = titles[position]
        }.attach()
        binding.vp.registerOnPageChangeCallback(object:ViewPager2.OnPageChangeCallback(){
            override fun onPageSelected(position: Int) {
//                binding.vp.setCurrentItem(position,false)
            }

        })
    }

    override fun initValue() {
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_version,menu)
        val version_ = menu!!.findItem(R.id.action_version)
        val versionName =  UpdateInteractor.getVersionName()
        version_.title = "版本号:$versionName"
        return super.onCreateOptionsMenu(menu)
    }
}