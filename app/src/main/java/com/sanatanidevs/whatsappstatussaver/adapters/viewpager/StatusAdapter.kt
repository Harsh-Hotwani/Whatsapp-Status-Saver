package com.sanatanidevs.whatsappstatussaver.adapters.viewpager

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.sanatanidevs.whatsappstatussaver.fragment.PhotosFragment
import com.sanatanidevs.whatsappstatussaver.fragment.TextArtFragment
import com.sanatanidevs.whatsappstatussaver.fragment.VideoFragment

class StatusAdapter(
    fragmentManager: FragmentManager,
    lifecycle: Lifecycle
) : FragmentStateAdapter(fragmentManager, lifecycle) {

    override fun getItemCount(): Int {
        return 3
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> PhotosFragment()
            1 -> VideoFragment()
            2 -> TextArtFragment()
            else -> {
                PhotosFragment()
            }
        }
    }
}