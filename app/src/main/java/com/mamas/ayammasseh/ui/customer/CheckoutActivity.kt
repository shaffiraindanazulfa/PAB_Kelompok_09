package com.mamas.ayammasseh.ui.customer

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.mamas.ayammasseh.R
import com.mamas.ayammasseh.data.model.CheckoutRequest
import com.mamas.ayammasseh.databinding.ActivityCheckoutBinding
import com.mamas.ayammasseh.utils.Formatter
import com.mamas.ayammasseh.utils.Resource

class CheckoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutBinding
    private val viewModel: CheckoutViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.rgOrderType.setOnCheckedChangeListener { _, checkedId ->
            binding.tilAddress.visibility = if (checkedId == R.id.rbAntar) View.VISIBLE else View.GONE
        }

        binding.btnOrder.setOnClickListener { submit() }

        viewModel.cart.observe(this) { result ->
            when (result) {
                is Resource.Success -> {
                    val cart = result.data
                    binding.tvItems.text = cart.items.joinToString("\n") {
                        "${it.quantity}x ${it.productName}  -  ${Formatter.rupiah(it.subtotal)}"
                    }
                    binding.tvTotal.text = "Total " + Formatter.rupiah(cart.totalPrice)
                    binding.btnOrder.isEnabled = cart.items.isNotEmpty()
                }
                is Resource.Error -> binding.tvItems.text = result.message
                is Resource.Loading -> {}
            }
        }

        viewModel.profile.observe(this) { result ->
            if (result is Resource.Success && binding.etAddress.text.isNullOrEmpty()) {
                binding.etAddress.setText(result.data.address)
            }
        }

        viewModel.orderResult.observe(this) { result ->
            binding.progressBar.visibility = if (result is Resource.Loading) View.VISIBLE else View.GONE
            binding.btnOrder.isEnabled = result !is Resource.Loading

            when (result) {
                is Resource.Success -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, PaymentActivity::class.java)
                    intent.putExtra("order_id", result.data.id)
                    startActivity(intent)
                    finish()
                }
                is Resource.Error -> Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                is Resource.Loading -> {}
            }
        }

        if (savedInstanceState == null) viewModel.load()
    }

    private fun submit() {
        val isDelivery = binding.rgOrderType.checkedRadioButtonId == R.id.rbAntar
        val address = binding.etAddress.text.toString().trim()

        binding.tilAddress.error = null
        if (isDelivery && address.isEmpty()) {
            binding.tilAddress.error = "Alamat wajib diisi untuk pesanan diantar"
            return
        }

        val request = CheckoutRequest(
            orderType = if (isDelivery) "antar" else "ambil",
            deliveryAddress = if (isDelivery) address else "",
            paymentMethod = if (binding.rgPayment.checkedRadioButtonId == R.id.rbQris) "qris" else "transfer",
            notes = binding.etNotes.text.toString().trim()
        )
        viewModel.checkout(request)
    }
}
