package com.mamas.ayammasseh.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.mamas.ayammasseh.databinding.FragmentDashboardBinding
import com.mamas.ayammasseh.utils.Formatter
import com.mamas.ayammasseh.utils.Resource
import com.mamas.ayammasseh.utils.SessionManager

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.tvGreeting.text = "Halo, ${SessionManager(requireContext()).getName()}"
        binding.swipeRefresh.setOnRefreshListener { viewModel.load() }

        binding.btnOpenOrders.setOnClickListener { (activity as? AdminMainActivity)?.openOrdersTab() }
        binding.cardWaiting.setOnClickListener { (activity as? AdminMainActivity)?.openOrdersTab() }

        viewModel.dashboard.observe(viewLifecycleOwner) { result ->
            binding.swipeRefresh.isRefreshing = result is Resource.Loading
            when (result) {
                is Resource.Success -> {
                    binding.tvError.visibility = View.GONE
                    val d = result.data
                    binding.tvWaiting.text = d.waitingVerification.toString()
                    binding.tvInProgress.text = d.inProgress.toString()
                    binding.tvOrdersToday.text = d.ordersToday.toString()
                    binding.tvLowStock.text = d.lowStockProducts.toString()
                    binding.tvRevenue.text = Formatter.rupiah(d.revenueToday)
                }
                is Resource.Error -> {
                    binding.tvError.text = result.message
                    binding.tvError.visibility = View.VISIBLE
                }
                is Resource.Loading -> {}
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
