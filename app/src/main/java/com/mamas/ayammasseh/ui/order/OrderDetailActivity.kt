package com.mamas.ayammasseh.ui.order

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mamas.ayammasseh.R
import com.mamas.ayammasseh.data.model.Order
import com.mamas.ayammasseh.databinding.ActivityOrderDetailBinding
import com.mamas.ayammasseh.databinding.DialogTextInputBinding
import com.mamas.ayammasseh.ui.customer.PaymentActivity
import com.mamas.ayammasseh.utils.Formatter
import com.mamas.ayammasseh.utils.Resource
import com.mamas.ayammasseh.utils.SessionManager

class OrderDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderDetailBinding
    private val viewModel: OrderDetailViewModel by viewModels()
    private var orderId = 0
    private var isAdmin = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        orderId = intent.getIntExtra("order_id", 0)
        isAdmin = SessionManager(this).isAdmin()

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.swipeRefresh.setOnRefreshListener { viewModel.load(orderId) }

        viewModel.order.observe(this) { result ->
            val loading = result is Resource.Loading
            binding.progressBar.visibility = if (loading && !binding.swipeRefresh.isRefreshing) View.VISIBLE else View.GONE
            if (!loading) binding.swipeRefresh.isRefreshing = false

            when (result) {
                is Resource.Success -> {
                    binding.tvError.visibility = View.GONE
                    showOrder(result.data)
                }
                is Resource.Error -> {
                    binding.tvError.text = result.message
                    binding.tvError.visibility = View.VISIBLE
                }
                is Resource.Loading -> {}
            }
        }

        viewModel.actionMessage.observe(this) { message ->
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }

        viewModel.actionLoading.observe(this) { loading ->
            binding.btnPrimary.isEnabled = !loading
            binding.btnSecondary.isEnabled = !loading
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.load(orderId)
    }

    private fun showOrder(order: Order) {
        binding.content.visibility = View.VISIBLE

        binding.tvOrderNumber.text = order.orderNumber
        binding.tvDate.text = order.createdAt
        binding.tvStatus.text = Formatter.orderStatus(order.orderStatus)
        binding.tvStatus.setTextColor(ContextCompat.getColor(this, Formatter.orderStatusColor(order.orderStatus)))

        //Informasi pesanan
        val info = StringBuilder()
        if (isAdmin) info.append("Customer: ${order.customerName} (${order.customerPhone})\n")
        info.append("Pengambilan: ${Formatter.orderType(order.orderType)}")
        if (order.orderType == "antar") info.append("\nAlamat: ${order.deliveryAddress}")
        if (!order.notes.isNullOrBlank()) info.append("\nCatatan: ${order.notes}")
        binding.tvInfo.text = info.toString()

        //Item
        binding.tvItems.text = order.items.orEmpty().joinToString("\n") { item ->
            val notes = if (item.notes.isNullOrBlank()) "" else " (${item.notes})"
            "${item.quantity}x ${item.productName}$notes  -  ${Formatter.rupiah(item.subtotal)}"
        }
        binding.tvTotal.text = "Total " + Formatter.rupiah(order.totalPrice)

        //Pembayaran
        val payment = order.payment
        val paymentText = StringBuilder("Metode: ${Formatter.paymentMethod(order.paymentMethod)}")
        if (payment == null) {
            paymentText.append("\nBukti bayar belum diunggah")
            binding.ivProof.visibility = View.GONE
        } else {
            paymentText.append("\nStatus: ${Formatter.paymentStatus(payment.paymentStatus)}")
            if (!payment.adminNote.isNullOrBlank()) paymentText.append("\nCatatan admin: ${payment.adminNote}")
            binding.ivProof.visibility = View.VISIBLE
            Glide.with(this).load(payment.proofImageUrl).placeholder(R.drawable.ic_placeholder).into(binding.ivProof)
        }
        binding.tvPayment.text = paymentText.toString()

        if (isAdmin) setupAdminActions(order) else setupCustomerActions(order)
    }

    private fun setupCustomerActions(order: Order) {
        when (order.orderStatus) {
            "menunggu_pembayaran" -> showButtons(
                primary = "Bayar Sekarang" to {
                    val intent = Intent(this, PaymentActivity::class.java)
                    intent.putExtra("order_id", orderId)
                    startActivity(intent)
                },
                secondary = "Batalkan" to { confirmCancel() }
            )
            "menunggu_verifikasi" -> showButtons(
                primary = null,
                secondary = "Batalkan Pesanan" to { confirmCancel() }
            )
            else -> showButtons(null, null)
        }
    }

    private fun setupAdminActions(order: Order) {
        when (order.orderStatus) {
            "menunggu_verifikasi" -> showButtons(
                primary = "Terima Pembayaran" to { viewModel.verifyPayment(orderId, true, "") },
                secondary = "Tolak" to { showRejectDialog() }
            )
            "menunggu_pembayaran" -> showButtons(
                primary = null,
                secondary = "Batalkan Pesanan" to { confirmCancel() }
            )
            "diproses" -> showButtons(
                primary = "Tandai Siap" to { viewModel.updateStatus(orderId, "siap") },
                secondary = "Batalkan" to { confirmCancel() }
            )
            "siap" -> showButtons(
                primary = "Tandai Selesai" to { viewModel.updateStatus(orderId, "selesai") },
                secondary = null
            )
            else -> showButtons(null, null)
        }
    }
    private fun showButtons(primary: Pair<String, () -> Unit>?, secondary: Pair<String, () -> Unit>?) {
        binding.actionBar.visibility = if (primary == null && secondary == null) View.GONE else View.VISIBLE

        binding.btnPrimary.visibility = if (primary == null) View.GONE else View.VISIBLE
        primary?.let { (text, action) ->
            binding.btnPrimary.text = text
            binding.btnPrimary.setOnClickListener { action() }
        }

        binding.btnSecondary.visibility = if (secondary == null) View.GONE else View.VISIBLE
        secondary?.let { (text, action) ->
            binding.btnSecondary.text = text
            binding.btnSecondary.setOnClickListener { action() }
        }
    }

    private fun confirmCancel() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Batalkan pesanan?")
            .setMessage("Pesanan yang dibatalkan tidak bisa dikembalikan.")
            .setNegativeButton("Tidak", null)
            .setPositiveButton("Ya, batalkan") { _, _ ->
                if (isAdmin) viewModel.updateStatus(orderId, "dibatalkan") else viewModel.cancel(orderId)
            }
            .show()
    }
    private fun showRejectDialog() {
        val dialogBinding = DialogTextInputBinding.inflate(layoutInflater)
        dialogBinding.tilFirst.hint = "Alasan penolakan"

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Tolak pembayaran")
            .setView(dialogBinding.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Tolak", null)
            .show()

        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val reason = dialogBinding.etFirst.text.toString().trim()
            if (reason.isEmpty()) {
                dialogBinding.tilFirst.error = "Alasan wajib diisi"
            } else {
                viewModel.verifyPayment(orderId, false, reason)
                dialog.dismiss()
            }
        }
    }
}
