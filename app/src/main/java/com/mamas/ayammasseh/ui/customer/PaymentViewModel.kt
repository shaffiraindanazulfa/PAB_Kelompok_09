package com.mamas.ayammasseh.ui.customer

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamas.ayammasseh.data.model.Order
import com.mamas.ayammasseh.data.model.PaymentInfo
import com.mamas.ayammasseh.data.repository.OrderRepository
import com.mamas.ayammasseh.utils.Resource
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

class PaymentViewModel : ViewModel() {

    private val repository = OrderRepository()

    private val _order = MutableLiveData<Resource<Order>>()
    val order: LiveData<Resource<Order>> = _order

    private val _paymentInfo = MutableLiveData<Resource<PaymentInfo>>()
    val paymentInfo: LiveData<Resource<PaymentInfo>> = _paymentInfo

    private val _uploadResult = MutableLiveData<Resource<Order>>()
    val uploadResult: LiveData<Resource<Order>> = _uploadResult

    fun load(orderId: Int) {
        _order.value = Resource.Loading
        viewModelScope.launch {
            _order.value = repository.getOrderDetail(orderId)
            _paymentInfo.value = repository.getPaymentInfo()
        }
    }

    fun upload(orderId: Int, image: MultipartBody.Part) {
        _uploadResult.value = Resource.Loading
        viewModelScope.launch {
            _uploadResult.value = repository.uploadPayment(orderId, image)
        }
    }
}
