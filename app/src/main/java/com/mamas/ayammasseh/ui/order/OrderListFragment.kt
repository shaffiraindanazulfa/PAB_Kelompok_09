package com.mamas.ayammasseh.ui.order

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.mamas.ayammasseh.R
import com.mamas.ayammasseh.databinding.FragmentOrderListBinding
import com.mamas.ayammasseh.utils.render
class OrderListFragment : Fragment() {

    private var _binding: FragmentOrderListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: OrderListViewModel by viewModels()
    private lateinit var adapter: OrderAdapter

    companion object {
        fun newInstance(isAdmin: Boolean) = OrderListFragment().apply {
            arguments = Bundle().apply { putBoolean("is_admin", isAdmin) }
        }
        private val STATUS_FILTERS = listOf(
            null to "Semua",
            "menunggu_verifikasi" to "Perlu Verifikasi",
            "diproses" to "Diproses",
            "siap" to "Siap",
            "menunggu_pembayaran" to "Belum Bayar",
            "selesai" to "Selesai",
            "dibatalkan" to "Batal"
        )
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOrderListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewModel.isAdmin = arguments?.getBoolean("is_admin") ?: false

        adapter = OrderAdapter(showCustomer = viewModel.isAdmin) { order ->
            val intent = Intent(requireContext(), OrderDetailActivity::class.java)
            intent.putExtra("order_id", order.id)
            startActivity(intent)
        }
        binding.listState.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.listState.recyclerView.adapter = adapter
        binding.listState.swipeRefresh.setOnRefreshListener { viewModel.loadOrders() }

        if (viewModel.isAdmin) setupAdminFilter()

        viewModel.orders.observe(viewLifecycleOwner) { result ->
            binding.listState.render(result, "Belum ada pesanan") { adapter.submitList(it) }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadOrders()
    }

    private fun setupAdminFilter() {
        binding.toolbar.title = "Pesanan Masuk"
        binding.adminFilter.visibility = View.VISIBLE
        binding.etSearch.doAfterTextChanged { viewModel.search(it.toString()) }

        STATUS_FILTERS.forEach { (status, label) ->
            val chip = layoutInflater.inflate(R.layout.item_chip, binding.chipGroup, false) as Chip
            chip.text = label
            chip.isChecked = status == viewModel.selectedStatus
            chip.setOnClickListener { viewModel.selectStatus(status) }
            binding.chipGroup.addView(chip)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
