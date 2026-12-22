package com.mamas.ayammasseh.ui.profile

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.mamas.ayammasseh.data.model.UpdateProfileRequest
import com.mamas.ayammasseh.databinding.ActivityEditProfileBinding
import com.mamas.ayammasseh.utils.ImageUtils
import com.mamas.ayammasseh.utils.Resource

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private val viewModel: ProfileViewModel by viewModels()
    private var newAvatar: Uri? = null
    private var formFilled = false

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            newAvatar = uri
            binding.ivAvatar.imageTintList = null
            Glide.with(this).load(uri).circleCrop().into(binding.ivAvatar)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnChangePhoto.setOnClickListener { pickImage.launch("image/*") }
        binding.btnSave.setOnClickListener { submit() }

        viewModel.profile.observe(this) { result ->
            if (result is Resource.Success && !formFilled) {
                formFilled = true
                val user = result.data
                binding.etName.setText(user.name)
                binding.etPhone.setText(user.phone)
                binding.etAddress.setText(user.address)
                if (user.avatarUrl != null && newAvatar == null) {
                    binding.ivAvatar.imageTintList = null
                    Glide.with(this).load(user.avatarUrl).circleCrop().into(binding.ivAvatar)
                }
            }
        }

        viewModel.saveResult.observe(this) { result ->
            binding.progressBar.visibility = if (result is Resource.Loading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = result !is Resource.Loading
            when (result) {
                is Resource.Success -> {
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                    finish()
                }
                is Resource.Error -> Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                is Resource.Loading -> {}
            }
        }

        viewModel.loadProfile()
    }

    private fun submit() {
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()

        binding.tilName.error = null
        binding.tilPhone.error = null
        if (name.isEmpty()) {
            binding.tilName.error = "Nama wajib diisi"
            return
        }
        if (!phone.matches(Regex("^[0-9]{10,14}$"))) {
            binding.tilPhone.error = "Nomor HP harus 10-14 digit angka"
            return
        }

        val avatarPart = newAvatar?.let { ImageUtils.uriToPart(this, it, "avatar") }
        viewModel.save(
            UpdateProfileRequest(name, phone, binding.etAddress.text.toString().trim()),
            avatarPart
        )
    }
}
