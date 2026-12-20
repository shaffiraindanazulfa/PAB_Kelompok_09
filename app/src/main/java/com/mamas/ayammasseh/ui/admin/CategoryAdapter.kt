package com.mamas.ayammasseh.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mamas.ayammasseh.data.model.Category
import com.mamas.ayammasseh.databinding.ItemCategoryBinding

class CategoryAdapter(
    private val onEdit: (Category) -> Unit,
    private val onDelete: (Category) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

    private var items: List<Category> = emptyList()

    fun submitList(newItems: List<Category>) {
        items = newItems
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: ItemCategoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCategoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val category = items[position]
        val b = holder.binding

        b.tvName.text = category.categoryName
        b.tvDescription.text = "${category.productCount} menu" +
            if (category.description.isNullOrBlank()) "" else " · ${category.description}"

        b.btnEdit.setOnClickListener { onEdit(category) }
        b.btnDelete.setOnClickListener { onDelete(category) }
    }
}
