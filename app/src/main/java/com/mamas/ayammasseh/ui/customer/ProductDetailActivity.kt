package com.mamas.ayammasseh.ui.customer

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.mamas.ayammasseh.R
import com.mamas.ayammasseh.data.model.Product
import com.mamas.ayammasseh.databinding.ActivityProductDetailBinding
import com.mamas.ayammasseh.utils.Formatter
import com.mamas.ayammasseh.utils.Resource

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding
    private val viewModel: ProductDetailViewModel by viewModels()
    private var product: Product? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        val productId = intent.getIntExtra("product_id", 0)

        binding.btnMinus.setOnClickListener { viewModel.decrease() }
        binding.btnPlus.setOnClickListener { viewModel.increase(product?.stock ?: 1) }
        binding.btnAddToCart.setOnClickListener {
            viewModel.addToCart(productId, binding.etNotes.text.toString().trim())
        }

        viewModel.product.observe(this) { result ->
            binding.progressBar.visibility = if (result is Resource.Loading) View.VISIBLE else View.GONE
            when (result) {
                is Resource.Success -> showProduct(result.data)
                is Resource.Error -> {
                    binding.tvError.text = result.message
                    binding.tvError.visibility = View.VISIBLE
                }
                is Resource.Loading -> {}
            }
        }

        viewModel.quantity.observe(this) { qty ->
            binding.tvQuantity.text = qty.toString()
            product?.let {
                binding.btnAddToCart.text = "Tambah ke Keranjang · ${Formatter.rupiah(it.price * qty)}"
            }
        }

        viewModel.addResult.observe(this) { result ->
            binding.btnAddToCart.isEnabled = result !is Resource.Loading
            when (result) {
                is Resource.Success -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    finish()
                }
                is Resource.Error -> Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                is Resource.Loading -> {}
            }
        }

        if (savedInstanceState == null) viewModel.load(productId)
    }

    private fun showProduct(data: Product) {
        product = data
        binding.content.visibility = View.VISIBLE
        binding.tvName.text = data.productName
        binding.tvCategory.text = data.categoryName
        binding.tvPrice.text = Formatter.rupiah(data.price)
        binding.tvDescription.text = data.description
        binding.tvStock.text = "Sisa stok: ${data.stock}"

        Glide.with(this)
            .load(data.imageUrl)
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_placeholder)
            .into(binding.ivImage)

        val canOrder = data.isAvailable && data.stock > 0
        binding.btnAddToCart.isEnabled = canOrder
        if (canOrder) {
            val qty = viewModel.quantity.value ?: 1
            binding.btnAddToCart.text = "Tambah ke Keranjang · ${Formatter.rupiah(data.price * qty)}"
        } else {
            binding.btnAddToCart.text = "Stok habis"
        }
    }
}
