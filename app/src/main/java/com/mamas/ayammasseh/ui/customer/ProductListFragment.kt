package com.mamas.ayammasseh.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mamas.ayammasseh.R
import com.mamas.ayammasseh.data.model.Category
import com.mamas.ayammasseh.data.model.Product
import com.mamas.ayammasseh.databinding.FragmentProductListBinding
import com.mamas.ayammasseh.ui.admin.CategoryActivity
import com.mamas.ayammasseh.ui.admin.ProductFormActivity
import com.mamas.ayammasseh.utils.Resource
import com.mamas.ayammasseh.utils.render
class ProductListFragment : Fragment() {

    private var _binding: FragmentProductListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProductListViewModel by viewModels()
    private lateinit var adapter: ProductAdapter
    private var isAdmin = false

    companion object {
        fun newInstance(isAdmin: Boolean) = ProductListFragment().apply {
            arguments = Bundle().apply { putBoolean("is_admin", isAdmin) }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProductListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        isAdmin = arguments?.getBoolean("is_admin") ?: false

        adapter = ProductAdapter(
            isAdmin = isAdmin,
            onClick = { product -> openProduct(product) },
            onDelete = { product -> confirmDelete(product) }
        )
        binding.listState.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.listState.recyclerView.adapter = adapter
        binding.listState.swipeRefresh.setOnRefreshListener { viewModel.loadProducts() }

        binding.etSearch.doAfterTextChanged { viewModel.search(it.toString()) }

        if (isAdmin) setupAdminViews()

        viewModel.products.observe(viewLifecycleOwner) { result ->
            binding.listState.render(result, "Menu tidak ditemukan") { adapter.submitList(it) }
        }

        viewModel.categories.observe(viewLifecycleOwner) { result ->
            if (result is Resource.Success) showCategoryChips(result.data)
        }

        viewModel.deleteResult.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Success -> Toast.makeText(requireContext(), result.message, Toast.LENGTH_SHORT).show()
                is Resource.Error -> Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show()
                is Resource.Loading -> {}
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadCategories()
        viewModel.loadProducts()
    }

    private fun setupAdminViews() {
        binding.toolbar.title = "Kelola Menu"
        binding.toolbar.inflateMenu(R.menu.menu_admin_products)
        binding.toolbar.setOnMenuItemClickListener {
            startActivity(Intent(requireContext(), CategoryActivity::class.java))
            true
        }
        binding.fabAdd.visibility = View.VISIBLE
        binding.fabAdd.setOnClickListener {
            startActivity(Intent(requireContext(), ProductFormActivity::class.java))
        }
    }

    private fun showCategoryChips(categories: List<Category>) {
        binding.chipGroup.removeAllViews()
        addChip("Semua", null)
        categories.forEach { addChip(it.categoryName, it.id) }
    }

    private fun addChip(label: String, categoryId: Int?) {
        val chip = layoutInflater.inflate(R.layout.item_chip, binding.chipGroup, false) as Chip
        chip.apply {
            text = label
            isChecked = categoryId == viewModel.selectedCategoryId
            setOnClickListener { viewModel.selectCategory(categoryId) }
        }
        binding.chipGroup.addView(chip)
    }

    private fun openProduct(product: Product) {
        val target = if (isAdmin) ProductFormActivity::class.java else ProductDetailActivity::class.java
        val intent = Intent(requireContext(), target)
        intent.putExtra("product_id", product.id)
        startActivity(intent)
    }

    private fun confirmDelete(product: Product) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus menu?")
            .setMessage("${product.productName} akan dihapus.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ -> viewModel.deleteProduct(product) }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
