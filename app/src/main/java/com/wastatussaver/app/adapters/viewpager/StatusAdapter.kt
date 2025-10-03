package com.wastatussaver.app.adapters.viewpager

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter

class StatusAdapter(
    fragment: Fragment,                  // pass the fragment itself
    private val fragments: ArrayList<Fragment>
) : FragmentStateAdapter(fragment) {    // FragmentStateAdapter(fragment) constructor
    override fun getItemCount(): Int = fragments.size
    override fun createFragment(position: Int): Fragment = fragments[position]
}