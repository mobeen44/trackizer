package com.example.trackizer.view.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter

class ListPageAdapter (fm: FragmentManager) : FragmentStatePagerAdapter(fm) {
    private var fragments: MutableList<Fragment> = mutableListOf()
    private var tabNames: MutableList<String> = mutableListOf()

    override fun getCount(): Int = fragments.size
    override fun getItem(position: Int): Fragment {
        return fragments.get(position)
    }

    fun addFragment(fragment: Fragment, tabName: String){
        fragments.add(fragment)
        tabNames.add(tabName)
    }

    override fun getPageTitle(position: Int): CharSequence {
        return tabNames.get(position)
    }
}