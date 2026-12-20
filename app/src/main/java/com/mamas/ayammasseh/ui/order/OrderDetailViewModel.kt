package com.mamas.ayammasseh.ui.order

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamas.ayammasseh.data.model.Order
import com.mamas.ayammasseh.data.repository.OrderRepository
import com.mamas.ayammasseh.utils.Resource
import kotlinx.coroutines.launch

class OrderDetailViewModel : ViewModel() {

    private val repository = OrderRepository()

    private val _order = MutableLiveData<Resource<Order>>()
    val order: LiveData<Resource<Order>> = _order

    private val _actionMessage = MutableLiveData<String>()
    val actionMessage: LiveData<String> = _actionMessage

    private val _actionLoading = MutableLiveData(false)
    val actionLoading: LiveData<Boolean> = _actionLoading

    fun load(orderId: Int) {
        _order.value = Resource.Loading
        viewModelScope.launch {
            _order.value = repository.getOrderDetail(orderId)
        }
    }

    private fun runAction(action: suspend () -> Resource<Order>) {
        _actionLoading.value = true
        viewModelScope.launch {
            when (val result = action()) {
                is Resource.Success -> {
                    _order.value = result
                    _actionMessage.value = result.message
                }
                is Resource.Error -> _actionMessage.value = result.message
                is Resource.Loading -> {}
            }
            _actionLoading.value = false
        }
    }

    //customer
    fun cancel(orderId: Int) = runAction { repository.cancelOrder(orderId) }

    //admin
    fun verifyPayment(orderId: Int, accept: Boolean, note: String) =
        runAction { repository.verifyPayment(orderId, accept, note) }

    fun updateStatus(orderId: Int, status: String) =
        runAction { repository.updateOrderStatus(orderId, status) }
}
