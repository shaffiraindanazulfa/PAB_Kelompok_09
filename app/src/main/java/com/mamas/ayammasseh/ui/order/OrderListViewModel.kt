package com.mamas.ayammasseh.ui.order

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamas.ayammasseh.data.model.Order
import com.mamas.ayammasseh.data.repository.OrderRepository
import com.mamas.ayammasseh.utils.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class OrderListViewModel : ViewModel() {

    private val repository = OrderRepository()

    private val _orders = MutableLiveData<Resource<List<Order>>>()
    val orders: LiveData<Resource<List<Order>>> = _orders

    var isAdmin = false

    //filter admin
    var selectedStatus: String? = null
        private set
    private var keyword: String? = null
    private var searchJob: Job? = null

    fun loadOrders() {
        _orders.value = Resource.Loading
        viewModelScope.launch {
            _orders.value = if (isAdmin) {
                repository.getAllOrders(selectedStatus, keyword)
            } else {
                repository.getMyOrders()
            }
        }
    }

    fun selectStatus(status: String?) {
        selectedStatus = status
        loadOrders()
    }

    fun search(text: String) {
        keyword = text.ifBlank { null }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadOrders()
        }
    }
}
