package com.mamas.ayammasseh.ui.admin

import android.content.DialogInterface
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mamas.ayammasseh.data.model.Category
import com.mamas.ayammasseh.databinding.ActivityCategoryBinding
import com.mamas.ayammasseh.databinding.DialogTextInputBinding
import com.mamas.ayammasseh.utils.render

class CategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCategoryBinding
    private val viewModel: CategoryViewModel by viewModels()
    private lateinit var adapter: CategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = CategoryAdapter(
            onEdit = { showForm(it) },
            onDelete = { confirmDelete(it) }
        )
        binding.listState.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.listState.recyclerView.adapter = adapter
        binding.listState.swipeRefresh.setOnRefreshListener { viewModel.load() }
        binding.fabAdd.setOnClickListener { showForm(null) }

        viewModel.categories.observe(this) { result ->
            binding.listState.render(result, "Belum ada kategori") { adapter.submitList(it) }
        }
        viewModel.actionMessage.observe(this) { message ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }

        viewModel.load()
    }

    private fun showForm(category: Category?) {
        val form = DialogTextInputBinding.inflate(layoutInflater)
        form.tilFirst.hint = "Nama kategori"
        form.tilSecond.hint = "Deskripsi (opsional)"
        form.tilSecond.visibility = android.view.View.VISIBLE
        form.etFirst.setText(category?.categoryName)
        form.etSecond.setText(category?.description)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (category == null) "Tambah kategori" else "Edit kategori")
            .setView(form.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .show()

        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val name = form.etFirst.text.toString().trim()
            if (name.isEmpty()) {
                form.tilFirst.error = "Nama wajib diisi"
            } else {
                viewModel.save(category?.id, name, form.etSecond.text.toString().trim())
                dialog.dismiss()
            }
        }
    }

    private fun confirmDelete(category: Category) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus kategori?")
            .setMessage("Kategori ${category.categoryName} akan dihapus. Kategori yang masih berisi menu tidak bisa dihapus.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ -> viewModel.delete(category) }
            .show()
    }
}
