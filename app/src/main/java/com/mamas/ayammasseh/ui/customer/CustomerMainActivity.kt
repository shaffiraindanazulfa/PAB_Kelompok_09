package com.mamas.ayammasseh.ui.customer

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.mamas.ayammasseh.R
import com.mamas.ayammasseh.databinding.ActivityMainBottomNavBinding
import com.mamas.ayammasseh.ui.order.OrderListFragment
import com.mamas.ayammasseh.ui.profile.ProfileFragment

class CustomerMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBottomNavBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBottomNavBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bottomNav.inflateMenu(R.menu.menu_customer_nav)
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_menu -> showFragment(ProductListFragment.newInstance(isAdmin = false))
                R.id.nav_cart -> showFragment(CartFragment())
                R.id.nav_orders -> showFragment(OrderListFragment.newInstance(isAdmin = false))
                R.id.nav_profile -> showFragment(ProfileFragment())
            }
            true
        }

        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = intent.getIntExtra("open_tab", R.id.nav_menu)
        }
    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
