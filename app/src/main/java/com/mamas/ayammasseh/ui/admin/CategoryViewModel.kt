package com.mamas.ayammasseh.ui.admin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamas.ayammasseh.data.model.Category
import com.mamas.ayammasseh.data.repository.MenuRepository
import com.mamas.ayammasseh.utils.Resource
import kotlinx.coroutines.launch

class CategoryViewModel : ViewModel() {

    private val repository = MenuRepository()

    private val _categories = MutableLiveData<Resource<List<Category>>>()
    val categories: LiveData<Resource<List<Category>>> = _categories

    private val _actionMessage = MutableLiveData<String>()
    val actionMessage: LiveData<String> = _actionMessage

    fun load() {
        _categories.value = Resource.Loading
        viewModelScope.launch {
            _categories.value = repository.getCategories()
        }
    }

    fun save(categoryId: Int?, name: String, description: String) {
        viewModelScope.launch {
            when (val result = repository.saveCategory(categoryId, name, description)) {
                is Resource.Success -> {
                    _actionMessage.value = result.message
                    load()
                }
                is Resource.Error -> _actionMessage.value = result.message
                is Resource.Loading -> {}
            }
        }
    }

    fun delete(category: Category) {
        viewModelScope.launch {
            when (val result = repository.deleteCategory(category.id)) {
                is Resource.Success -> {
                    _actionMessage.value = result.message
                    load()
                }
                is Resource.Error -> _actionMessage.value = result.message
                is Resource.Loading -> {}
            }
        }
    }
}
