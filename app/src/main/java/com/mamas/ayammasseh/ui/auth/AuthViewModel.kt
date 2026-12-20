package com.mamas.ayammasseh.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamas.ayammasseh.data.model.RegisterRequest
import com.mamas.ayammasseh.data.model.User
import com.mamas.ayammasseh.data.repository.AuthRepository
import com.mamas.ayammasseh.utils.Resource
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _loginResult = MutableLiveData<Resource<User>>()
    val loginResult: LiveData<Resource<User>> = _loginResult

    private val _registerResult = MutableLiveData<Resource<String>>()
    val registerResult: LiveData<Resource<String>> = _registerResult

    fun login(email: String, password: String) {
        _loginResult.value = Resource.Loading
        viewModelScope.launch {
            _loginResult.value = repository.login(email, password)
        }
    }

    fun register(request: RegisterRequest) {
        _registerResult.value = Resource.Loading
        viewModelScope.launch {
            _registerResult.value = repository.register(request)
        }
    }
}
