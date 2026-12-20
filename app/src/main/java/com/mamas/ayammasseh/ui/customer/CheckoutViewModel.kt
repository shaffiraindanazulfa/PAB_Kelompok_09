package com.mamas.ayammasseh.ui.customer

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamas.ayammasseh.data.model.CartData
import com.mamas.ayammasseh.data.model.CheckoutRequest
import com.mamas.ayammasseh.data.model.Order
import com.mamas.ayammasseh.data.model.User
import com.mamas.ayammasseh.data.repository.AuthRepository
import com.mamas.ayammasseh.data.repository.OrderRepository
import com.mamas.ayammasseh.utils.Resource
import kotlinx.coroutines.launch

class CheckoutViewModel : ViewModel() {

    private val orderRepository = OrderRepository()
    private val authRepository = AuthRepository()

    private val _cart = MutableLiveData<Resource<CartData>>()
    val cart: LiveData<Resource<CartData>> = _cart

    private val _profile = MutableLiveData<Resource<User>>()
    val profile: LiveData<Resource<User>> = _profile

    private val _orderResult = MutableLiveData<Resource<Order>>()
    val orderResult: LiveData<Resource<Order>> = _orderResult

    fun load() {
        viewModelScope.launch {
            _cart.value = orderRepository.getCart()
            _profile.value = authRepository.getProfile()
        }
    }

    fun checkout(request: CheckoutRequest) {
        _orderResult.value = Resource.Loading
        viewModelScope.launch {
            _orderResult.value = orderRepository.checkout(request)
        }
    }
}
