package com.mamas.ayammasseh.ui.admin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamas.ayammasseh.data.model.Category
import com.mamas.ayammasseh.data.model.Product
import com.mamas.ayammasseh.data.repository.MenuRepository
import com.mamas.ayammasseh.utils.Resource
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

class ProductFormViewModel : ViewModel() {

    private val repository = MenuRepository()

    private val _categories = MutableLiveData<Resource<List<Category>>>()
    val categories: LiveData<Resource<List<Category>>> = _categories

    private val _product = MutableLiveData<Resource<Product>>()
    val product: LiveData<Resource<Product>> = _product

    private val _saveResult = MutableLiveData<Resource<Product>>()
    val saveResult: LiveData<Resource<Product>> = _saveResult

    fun load(productId: Int?) {
        viewModelScope.launch {
            _categories.value = repository.getCategories()
            if (productId != null) {
                _product.value = repository.getProductDetail(productId)
            }
        }
    }

    fun save(
        productId: Int?, categoryId: Int, name: String, description: String,
        price: String, stock: String, isAvailable: Boolean, image: MultipartBody.Part?
    ) {
        _saveResult.value = Resource.Loading
        viewModelScope.launch {
            _saveResult.value = repository.saveProduct(
                productId, categoryId, name, description, price, stock, isAvailable, image
            )
        }
    }
}
