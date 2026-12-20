package com.mamas.ayammasseh.ui.auth

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.mamas.ayammasseh.data.model.RegisterRequest
import com.mamas.ayammasseh.databinding.ActivityRegisterBinding
import com.mamas.ayammasseh.utils.Resource

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnRegister.setOnClickListener { submit() }

        viewModel.registerResult.observe(this) { result ->
            binding.progressBar.visibility = if (result is Resource.Loading) View.VISIBLE else View.GONE
            binding.btnRegister.isEnabled = result !is Resource.Loading

            when (result) {
                is Resource.Success -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    finish()
                }
                is Resource.Error -> Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                is Resource.Loading -> {}
            }
        }
    }

    private fun submit() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirm = binding.etConfirm.text.toString()

        listOf(binding.tilName, binding.tilEmail, binding.tilPhone, binding.tilPassword, binding.tilConfirm)
            .forEach { it.error = null }

        var valid = true
        if (name.isEmpty()) {
            binding.tilName.error = "Nama wajib diisi"; valid = false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Email tidak valid"; valid = false
        }
        if (!phone.matches(Regex("^[0-9]{10,14}$"))) {
            binding.tilPhone.error = "Nomor HP harus 10-14 digit angka"; valid = false
        }
        if (password.length < 6) {
            binding.tilPassword.error = "Password minimal 6 karakter"; valid = false
        }
        if (confirm != password) {
            binding.tilConfirm.error = "Password tidak sama"; valid = false
        }
        if (!valid) return

        viewModel.register(RegisterRequest(name, email, phone, password, address))
    }
}
