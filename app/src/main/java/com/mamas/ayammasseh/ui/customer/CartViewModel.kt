package com.mamas.ayammasseh.ui.customer

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamas.ayammasseh.data.model.CartData
import com.mamas.ayammasseh.data.repository.OrderRepository
import com.mamas.ayammasseh.utils.Resource
import kotlinx.coroutines.launch

class CartViewModel : ViewModel() {

    private val repository = OrderRepository()

    private val _cart = MutableLiveData<Resource<CartData>>()
    val cart: LiveData<Resource<CartData>> = _cart

    private val _actionError = MutableLiveData<String>()
    val actionError: LiveData<String> = _actionError

    fun loadCart() {
        _cart.value = Resource.Loading
        viewModelScope.launch {
            _cart.value = repository.getCart()
        }
    }

    fun updateQuantity(cartItemId: Int, quantity: Int) {
        viewModelScope.launch {
            val result = repository.updateCart(cartItemId, quantity)
            if (result is Resource.Error) _actionError.value = result.message
            loadCart()
        }
    }

    fun removeItem(cartItemId: Int) {
        viewModelScope.launch {
            val result = repository.removeFromCart(cartItemId)
            if (result is Resource.Error) _actionError.value = result.message
            loadCart()
        }
    }
}
