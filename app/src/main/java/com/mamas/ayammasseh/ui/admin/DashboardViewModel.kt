package com.mamas.ayammasseh.ui.admin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamas.ayammasseh.data.model.Dashboard
import com.mamas.ayammasseh.data.repository.OrderRepository
import com.mamas.ayammasseh.utils.Resource
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {

    private val repository = OrderRepository()

    private val _dashboard = MutableLiveData<Resource<Dashboard>>()
    val dashboard: LiveData<Resource<Dashboard>> = _dashboard

    fun load() {
        _dashboard.value = Resource.Loading
        viewModelScope.launch {
            _dashboard.value = repository.getDashboard()
        }
    }
}
