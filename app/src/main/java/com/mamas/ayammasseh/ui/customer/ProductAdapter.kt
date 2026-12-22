package com.mamas.ayammasseh.ui.customer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mamas.ayammasseh.R
import com.mamas.ayammasseh.data.model.Product
import com.mamas.ayammasseh.databinding.ItemProductBinding
import com.mamas.ayammasseh.utils.Formatter

class ProductAdapter(
    private val isAdmin: Boolean,
    private val onClick: (Product) -> Unit,
    private val onDelete: (Product) -> Unit = {}
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    private var items: List<Product> = emptyList()

    fun submitList(newItems: List<Product>) {
        items = newItems
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = items[position]
        val b = holder.binding

        b.tvName.text = product.productName
        b.tvDescription.text = product.description
        b.tvPrice.text = Formatter.rupiah(product.price)

        Glide.with(b.ivImage)
            .load(product.imageUrl)
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_placeholder)
            .into(b.ivImage)

        if (isAdmin) {
            b.tvStock.visibility = View.VISIBLE
            val status = if (product.isAvailable) "Tersedia" else "Tidak dijual"
            b.tvStock.text = "Stok ${product.stock} · $status"
            b.btnEdit.visibility = View.VISIBLE
            b.btnDelete.visibility = View.VISIBLE
            b.btnEdit.setOnClickListener { onClick(product) }
            b.btnDelete.setOnClickListener { onDelete(product) }
        }

        holder.itemView.setOnClickListener { onClick(product) }
    }
}
