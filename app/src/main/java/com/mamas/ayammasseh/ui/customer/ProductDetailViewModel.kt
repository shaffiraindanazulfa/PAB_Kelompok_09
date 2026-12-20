package com.mamas.ayammasseh.ui.customer

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamas.ayammasseh.data.model.Product
import com.mamas.ayammasseh.data.repository.MenuRepository
import com.mamas.ayammasseh.data.repository.OrderRepository
import com.mamas.ayammasseh.utils.Resource
import kotlinx.coroutines.launch

class ProductDetailViewModel : ViewModel() {

    private val menuRepository = MenuRepository()
    private val orderRepository = OrderRepository()

    private val _product = MutableLiveData<Resource<Product>>()
    val product: LiveData<Resource<Product>> = _product

    private val _addResult = MutableLiveData<Resource<String>>()
    val addResult: LiveData<Resource<String>> = _addResult

    private val _quantity = MutableLiveData(1)
    val quantity: LiveData<Int> = _quantity

    fun load(productId: Int) {
        _product.value = Resource.Loading
        viewModelScope.launch {
            _product.value = menuRepository.getProductDetail(productId)
        }
    }

    fun increase(maxStock: Int) {
        val current = _quantity.value ?: 1
        if (current < maxStock) _quantity.value = current + 1
    }

    fun decrease() {
        val current = _quantity.value ?: 1
        if (current > 1) _quantity.value = current - 1
    }

    fun addToCart(productId: Int, notes: String) {
        _addResult.value = Resource.Loading
        viewModelScope.launch {
            _addResult.value = orderRepository.addToCart(productId, _quantity.value ?: 1, notes)
        }
    }
}
