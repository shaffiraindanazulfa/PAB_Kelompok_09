package com.mamas.ayammasseh.ui.customer

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamas.ayammasseh.data.model.Category
import com.mamas.ayammasseh.data.model.Product
import com.mamas.ayammasseh.data.repository.MenuRepository
import com.mamas.ayammasseh.utils.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ProductListViewModel : ViewModel() {

    private val repository = MenuRepository()

    private val _products = MutableLiveData<Resource<List<Product>>>()
    val products: LiveData<Resource<List<Product>>> = _products

    private val _categories = MutableLiveData<Resource<List<Category>>>()
    val categories: LiveData<Resource<List<Category>>> = _categories

    private val _deleteResult = MutableLiveData<Resource<String>>()
    val deleteResult: LiveData<Resource<String>> = _deleteResult

    private var keyword: String? = null
    var selectedCategoryId: Int? = null
        private set

    private var searchJob: Job? = null

    fun loadCategories() {
        viewModelScope.launch {
            _categories.value = repository.getCategories()
        }
    }

    fun loadProducts() {
        _products.value = Resource.Loading
        viewModelScope.launch {
            _products.value = repository.getProducts(keyword, selectedCategoryId)
        }
    }

    fun search(text: String) {
        keyword = text.ifBlank { null }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadProducts()
        }
    }

    fun selectCategory(categoryId: Int?) {
        selectedCategoryId = categoryId
        loadProducts()
    }

    fun deleteProduct(product: Product) {
        _deleteResult.value = Resource.Loading
        viewModelScope.launch {
            val result = repository.deleteProduct(product.id)
            _deleteResult.value = result
            if (result is Resource.Success) loadProducts()
        }
    }
}
