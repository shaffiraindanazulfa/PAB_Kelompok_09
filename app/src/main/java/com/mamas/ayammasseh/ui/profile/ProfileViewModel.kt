package com.mamas.ayammasseh.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamas.ayammasseh.data.model.UpdateProfileRequest
import com.mamas.ayammasseh.data.model.User
import com.mamas.ayammasseh.data.repository.AuthRepository
import com.mamas.ayammasseh.utils.Resource
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
class ProfileViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _profile = MutableLiveData<Resource<User>>()
    val profile: LiveData<Resource<User>> = _profile

    private val _saveResult = MutableLiveData<Resource<String>>()
    val saveResult: LiveData<Resource<String>> = _saveResult

    private val _loggedOut = MutableLiveData<Boolean>()
    val loggedOut: LiveData<Boolean> = _loggedOut

    fun loadProfile() {
        _profile.value = Resource.Loading
        viewModelScope.launch {
            _profile.value = repository.getProfile()
        }
    }

    fun save(request: UpdateProfileRequest, avatar: MultipartBody.Part?) {
        _saveResult.value = Resource.Loading
        viewModelScope.launch {
            val result = repository.updateProfile(request)
            if (result is Resource.Error) {
                _saveResult.value = result
                return@launch
            }
            if (avatar != null) {
                val avatarResult = repository.updateAvatar(avatar)
                if (avatarResult is Resource.Error) {
                    _saveResult.value = avatarResult
                    return@launch
                }
            }
            _saveResult.value = Resource.Success("Profil berhasil diperbarui", "Profil berhasil diperbarui")
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _loggedOut.value = true
        }
    }
}
