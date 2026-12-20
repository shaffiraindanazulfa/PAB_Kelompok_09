package com.mamas.ayammasseh.ui.order

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.mamas.ayammasseh.data.model.Order
import com.mamas.ayammasseh.databinding.ItemOrderBinding
import com.mamas.ayammasseh.utils.Formatter

class OrderAdapter(
    private val showCustomer: Boolean,
    private val onClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

    private var items: List<Order> = emptyList()

    fun submitList(newItems: List<Order>) {
        items = newItems
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: ItemOrderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val order = items[position]
        val b = holder.binding
        val context = holder.itemView.context

        b.tvOrderNumber.text = order.orderNumber
        b.tvStatus.text = Formatter.orderStatus(order.orderStatus)
        b.tvStatus.setTextColor(ContextCompat.getColor(context, Formatter.orderStatusColor(order.orderStatus)))
        b.tvInfo.text = "${order.createdAt} · ${order.itemCount} item · ${Formatter.orderType(order.orderType)}"
        b.tvTotal.text = Formatter.rupiah(order.totalPrice)

        if (showCustomer) {
            b.tvCustomer.visibility = View.VISIBLE
            b.tvCustomer.text = order.customerName
        }

        holder.itemView.setOnClickListener { onClick(order) }
    }
}
