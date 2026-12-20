package com.mamas.ayammasseh.ui.admin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.mamas.ayammasseh.R
import com.mamas.ayammasseh.databinding.ActivityMainBottomNavBinding
import com.mamas.ayammasseh.ui.customer.ProductListFragment
import com.mamas.ayammasseh.ui.order.OrderListFragment
import com.mamas.ayammasseh.ui.profile.ProfileFragment

class AdminMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBottomNavBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBottomNavBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bottomNav.inflateMenu(R.menu.menu_admin_nav)
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> showFragment(DashboardFragment())
                R.id.nav_orders -> showFragment(OrderListFragment.newInstance(isAdmin = true))
                R.id.nav_products -> showFragment(ProductListFragment.newInstance(isAdmin = true))
                R.id.nav_profile -> showFragment(ProfileFragment())
            }
            true
        }

        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = R.id.nav_dashboard
        }
    }

    fun openOrdersTab() {
        binding.bottomNav.selectedItemId = R.id.nav_orders
    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
