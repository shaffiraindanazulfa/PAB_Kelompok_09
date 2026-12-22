package com.mamas.ayammasseh.ui.customer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mamas.ayammasseh.R
import com.mamas.ayammasseh.data.model.CartItem
import com.mamas.ayammasseh.databinding.ItemCartBinding
import com.mamas.ayammasseh.utils.Formatter

class CartAdapter(
    private val onChangeQuantity: (CartItem, Int) -> Unit,
    private val onDelete: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    private var items: List<CartItem> = emptyList()

    fun submitList(newItems: List<CartItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val b = holder.binding

        b.tvName.text = item.productName
        b.tvSubtotal.text = Formatter.rupiah(item.subtotal)
        b.tvQuantity.text = item.quantity.toString()
        b.tvNotes.text = item.notes
        b.tvNotes.visibility = if (item.notes.isNullOrBlank()) View.GONE else View.VISIBLE

        Glide.with(b.ivImage)
            .load(item.imageUrl)
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_placeholder)
            .into(b.ivImage)

        b.btnPlus.setOnClickListener { onChangeQuantity(item, item.quantity + 1) }
        b.btnMinus.setOnClickListener {
            if (item.quantity > 1) onChangeQuantity(item, item.quantity - 1) else onDelete(item)
        }
        b.btnDelete.setOnClickListener { onDelete(item) }
    }
}
