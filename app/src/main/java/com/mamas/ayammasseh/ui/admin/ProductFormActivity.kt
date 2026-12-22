package com.mamas.ayammasseh.ui.admin

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.mamas.ayammasseh.R
import com.mamas.ayammasseh.data.model.Category
import com.mamas.ayammasseh.data.model.Product
import com.mamas.ayammasseh.databinding.ActivityProductFormBinding
import com.mamas.ayammasseh.utils.ImageUtils
import com.mamas.ayammasseh.utils.Resource
class ProductFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductFormBinding
    private val viewModel: ProductFormViewModel by viewModels()

    private var productId: Int? = null
    private var categories: List<Category> = emptyList()
    private var selectedCategoryId: Int? = null
    private var newImage: Uri? = null
    private var formFilled = false

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            newImage = uri
            binding.ivImage.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getIntExtra("product_id", 0)
        productId = if (id == 0) null else id
        binding.toolbar.title = if (productId == null) "Tambah Menu" else "Edit Menu"
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnPickImage.setOnClickListener { pickImage.launch("image/*") }
        binding.btnSave.setOnClickListener { submit() }

        binding.actCategory.setOnItemClickListener { _, _, position, _ ->
            selectedCategoryId = categories[position].id
            binding.tilCategory.error = null
        }

        viewModel.categories.observe(this) { result ->
            when (result) {
                is Resource.Success -> {
                    categories = result.data
                    val names = categories.map { it.categoryName }
                    binding.actCategory.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, names))
                }
                is Resource.Error -> Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                is Resource.Loading -> {}
            }
        }

        viewModel.product.observe(this) { result ->
            if (result is Resource.Success && !formFilled) {
                formFilled = true
                fillForm(result.data)
            }
        }

        viewModel.saveResult.observe(this) { result ->
            binding.progressBar.visibility = if (result is Resource.Loading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = result !is Resource.Loading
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

    private fun fillForm(product: Product) {
        binding.etName.setText(product.productName)
        binding.etPrice.setText(product.price.toLong().toString())
        binding.etStock.setText(product.stock.toString())
        binding.etDescription.setText(product.description)
        binding.switchAvailable.isChecked = product.isAvailable

        selectedCategoryId = product.categoryId
        binding.actCategory.setText(product.categoryName, false)  // false = jangan buka dropdown

        Glide.with(this)
            .load(product.imageUrl)
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_placeholder)
            .into(binding.ivImage)
    }

    private fun submit() {
        val name = binding.etName.text.toString().trim()
        val price = binding.etPrice.text.toString().trim()
        val stock = binding.etStock.text.toString().trim()

        listOf(binding.tilName, binding.tilCategory, binding.tilPrice, binding.tilStock).forEach { it.error = null }

        var valid = true
        if (name.isEmpty()) {
            binding.tilName.error = "Nama menu wajib diisi"; valid = false
        }
        val categoryId = selectedCategoryId
        if (categoryId == null) {
            binding.tilCategory.error = "Pilih kategori"; valid = false
        }
        if ((price.toLongOrNull() ?: 0L) <= 0L) {
            binding.tilPrice.error = "Harga harus lebih dari 0"; valid = false
        }
        if (stock.toIntOrNull() == null) {
            binding.tilStock.error = "Stok wajib diisi angka"; valid = false
        }
        if (!valid || categoryId == null) return

        val imagePart = newImage?.let { ImageUtils.uriToPart(this, it, "image") }

        viewModel.save(
            productId, categoryId, name,
            binding.etDescription.text.toString().trim(),
            price, stock, binding.switchAvailable.isChecked, imagePart
        )
    }
}
