package com.example.appenveda

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.appenveda.HomeFragment
import com.example.appenveda.SearchFragment
import com.example.appenveda.BookFragment
import com.example.appenveda.CameraFragment
import com.example.appenveda.EventFragment

class ViewPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int {
        return 5  // Número de fragmentos que tienes
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> HomeFragment()
            1 -> SearchFragment()
            2 -> CameraFragment()
            3 -> BookFragment()
            4 -> EventFragment()
            else -> HomeFragment()
        }
    }
}
