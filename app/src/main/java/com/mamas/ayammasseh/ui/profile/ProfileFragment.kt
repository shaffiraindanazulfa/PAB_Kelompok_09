package com.mamas.ayammasseh.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mamas.ayammasseh.R
import com.mamas.ayammasseh.data.model.User
import com.mamas.ayammasseh.databinding.FragmentProfileBinding
import com.mamas.ayammasseh.ui.auth.LoginActivity
import com.mamas.ayammasseh.utils.Resource
import com.mamas.ayammasseh.utils.SessionManager
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnEdit.setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }
        binding.btnLogout.setOnClickListener { confirmLogout() }

        viewModel.profile.observe(viewLifecycleOwner) { result ->
            binding.progressBar.visibility = if (result is Resource.Loading) View.VISIBLE else View.GONE
            when (result) {
                is Resource.Success -> showProfile(result.data)
                is Resource.Error -> Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show()
                is Resource.Loading -> {}
            }
        }

        viewModel.loggedOut.observe(viewLifecycleOwner) { done ->
            if (done) {
                SessionManager(requireContext()).clear()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadProfile()
    }

    private fun showProfile(user: User) {
        binding.tvName.text = user.name
        binding.tvRole.text = if (user.role == "admin") "Admin" else "Customer"
        binding.tvDetail.text = "Email: ${user.email}\nNo. HP: ${user.phone}\nAlamat: ${user.address.orEmpty().ifBlank { "-" }}"

        if (user.avatarUrl != null) {
            binding.ivAvatar.imageTintList = null
            Glide.with(this).load(user.avatarUrl).circleCrop().into(binding.ivAvatar)
        }
    }

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Keluar dari akun?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Keluar") { _, _ -> viewModel.logout() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
