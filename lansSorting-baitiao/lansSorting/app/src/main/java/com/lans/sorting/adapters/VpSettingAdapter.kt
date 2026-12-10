package com.lans.sorting.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class VpSettingAdapter(activity: FragmentActivity, val list: List<Fragment>) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int {
       return  list.size

    }

    override fun createFragment(position: Int): Fragment {
       return list[position]
    }
}