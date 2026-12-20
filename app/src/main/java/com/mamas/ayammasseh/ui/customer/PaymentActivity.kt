package com.mamas.ayammasseh.ui.customer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.mamas.ayammasseh.data.model.Order
import com.mamas.ayammasseh.data.model.PaymentInfo
import com.mamas.ayammasseh.databinding.ActivityPaymentBinding
import com.mamas.ayammasseh.ui.order.OrderDetailActivity
import com.mamas.ayammasseh.utils.Formatter
import com.mamas.ayammasseh.utils.ImageUtils
import com.mamas.ayammasseh.utils.Resource

class PaymentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentBinding
    private val viewModel: PaymentViewModel by viewModels()
    private var orderId = 0
    private var paymentMethod = "transfer"
    private var selectedImage: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImage = uri
            binding.ivProof.setImageURI(uri)
            binding.btnUpload.isEnabled = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        orderId = intent.getIntExtra("order_id", 0)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnPickImage.setOnClickListener { pickImage.launch("image/*") }
        binding.btnUpload.setOnClickListener { upload() }

        viewModel.order.observe(this) { result ->
            when (result) {
                is Resource.Success -> showOrder(result.data)
                is Resource.Error -> Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                is Resource.Loading -> {}
            }
        }

        viewModel.paymentInfo.observe(this) { result ->
            if (result is Resource.Success) showPaymentInfo(result.data)
        }

        viewModel.uploadResult.observe(this) { result ->
            binding.progressBar.visibility = if (result is Resource.Loading) View.VISIBLE else View.GONE
            binding.btnUpload.isEnabled = result !is Resource.Loading && selectedImage != null

            when (result) {
                is Resource.Success -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    val intent = Intent(this, OrderDetailActivity::class.java)
                    intent.putExtra("order_id", orderId)
                    startActivity(intent)
                    finish()
                }
                is Resource.Error -> Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                is Resource.Loading -> {}
            }
        }

        if (savedInstanceState == null) viewModel.load(orderId)
    }

    private fun showOrder(order: Order) {
        paymentMethod = order.paymentMethod
        binding.tvOrderNumber.text = "Pesanan ${order.orderNumber}"
        binding.tvTotal.text = Formatter.rupiah(order.totalPrice)
        binding.tvMethod.text = Formatter.paymentMethod(order.paymentMethod)

        val payment = order.payment
        if (payment != null && payment.paymentStatus == "ditolak") {
            binding.tvRejected.text = "Pembayaran sebelumnya ditolak: ${payment.adminNote}\nSilakan unggah ulang bukti yang benar."
            binding.tvRejected.visibility = View.VISIBLE
        }
    }

    private fun showPaymentInfo(info: PaymentInfo) {
        if (paymentMethod == "qris") {
            if (info.qrisImageUrl != null) {
                binding.tvPaymentInfo.text = "Scan kode QRIS di bawah ini."
                binding.ivQris.visibility = View.VISIBLE
                Glide.with(this).load(info.qrisImageUrl).into(binding.ivQris)
            } else {
                binding.tvPaymentInfo.text = "Kode QRIS belum tersedia. Silakan minta ke warung."
            }
        } else {
            binding.tvPaymentInfo.text =
                "Bank: ${info.bankName}\nNo. rekening: ${info.accountNumber}\nAtas nama: ${info.accountName}"
        }
    }

    private fun upload() {
        val uri = selectedImage ?: return
        val part = ImageUtils.uriToPart(this, uri, "proof_image")
        if (part == null) {
            Toast.makeText(this, "Gambar tidak bisa dibaca, pilih gambar lain", Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.upload(orderId, part)
    }
}
