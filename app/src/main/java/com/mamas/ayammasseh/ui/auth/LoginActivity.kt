package com.mamas.ayammasseh.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.mamas.ayammasseh.databinding.ActivityLoginBinding
import com.mamas.ayammasseh.ui.admin.AdminMainActivity
import com.mamas.ayammasseh.ui.customer.CustomerMainActivity
import com.mamas.ayammasseh.utils.Resource
import com.mamas.ayammasseh.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)

        if (session.isLoggedIn()) {
            openHome()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener { submit() }
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        viewModel.loginResult.observe(this) { result ->
            binding.progressBar.visibility = if (result is Resource.Loading) View.VISIBLE else View.GONE
            binding.btnLogin.isEnabled = result !is Resource.Loading

            when (result) {
                is Resource.Success -> {
                    session.saveLogin(result.data)
                    Toast.makeText(this, "Selamat datang, ${result.data.name}", Toast.LENGTH_SHORT).show()
                    openHome()
                }
                is Resource.Error -> Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                is Resource.Loading -> {}
            }
        }
    }

    private fun submit() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        binding.tilEmail.error = null
        binding.tilPassword.error = null

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Email tidak valid"
            return
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = "Password wajib diisi"
            return
        }
        viewModel.login(email, password)
    }

    private fun openHome() {
        val target = if (session.isAdmin()) AdminMainActivity::class.java else CustomerMainActivity::class.java
        startActivity(Intent(this, target))
        finish()
    }
}
