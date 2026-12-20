package com.mamas.ayammasseh.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.mamas.ayammasseh.databinding.FragmentCartBinding
import com.mamas.ayammasseh.utils.Formatter
import com.mamas.ayammasseh.utils.Resource
import com.mamas.ayammasseh.utils.render

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CartViewModel by viewModels()
    private lateinit var adapter: CartAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = CartAdapter(
            onChangeQuantity = { item, qty -> viewModel.updateQuantity(item.cartItemId, qty) },
            onDelete = { item -> viewModel.removeItem(item.cartItemId) }
        )
        binding.listState.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.listState.recyclerView.adapter = adapter
        binding.listState.swipeRefresh.setOnRefreshListener { viewModel.loadCart() }

        binding.btnCheckout.setOnClickListener {
            startActivity(Intent(requireContext(), CheckoutActivity::class.java))
        }

        viewModel.cart.observe(viewLifecycleOwner) { result ->
            val listResult = when (result) {
                is Resource.Success -> Resource.Success(result.data.items, result.message)
                is Resource.Error -> result
                is Resource.Loading -> result
            }
            binding.listState.render(listResult, "Keranjang masih kosong") { adapter.submitList(it) }

            if (result is Resource.Success) {
                binding.tvTotal.text = Formatter.rupiah(result.data.totalPrice)
                binding.bottomBar.visibility = if (result.data.items.isEmpty()) View.GONE else View.VISIBLE
            } else if (result is Resource.Error) {
                binding.bottomBar.visibility = View.GONE
            }
        }

        viewModel.actionError.observe(viewLifecycleOwner) { message ->
            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadCart()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
