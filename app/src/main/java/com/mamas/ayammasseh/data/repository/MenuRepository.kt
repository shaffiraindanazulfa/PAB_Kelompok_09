package com.mamas.ayammasseh.data.repository

import com.mamas.ayammasseh.data.model.CategoryRequest
import com.mamas.ayammasseh.data.remote.ApiClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class MenuRepository : BaseRepository() {

    private val api = ApiClient.service

    suspend fun getProducts(keyword: String?, categoryId: Int?) =
        safeApiCall { api.getProducts(keyword, categoryId) }

    suspend fun getProductDetail(id: Int) =
        safeApiCall { api.getProductDetail(id) }

    suspend fun getCategories() =
        safeApiCall { api.getCategories() }

    //Admin: menu

    private fun productFields(
        categoryId: Int, name: String, description: String,
        price: String, stock: String, isAvailable: Boolean
    ): Map<String, RequestBody> {
        val text = "text/plain".toMediaType()
        return mapOf(
            "category_id" to categoryId.toString().toRequestBody(text),
            "product_name" to name.toRequestBody(text),
            "description" to description.toRequestBody(text),
            "price" to price.toRequestBody(text),
            "stock" to stock.toRequestBody(text),
            "is_available" to (if (isAvailable) "1" else "0").toRequestBody(text)
        )
    }

    suspend fun saveProduct(
        productId: Int?,
        categoryId: Int, name: String, description: String,
        price: String, stock: String, isAvailable: Boolean,
        image: MultipartBody.Part?
    ) = safeApiCall {
        val fields = productFields(categoryId, name, description, price, stock, isAvailable)
        if (productId == null) api.addProduct(fields, image)
        else api.updateProduct(productId, fields, image)
    }

    suspend fun deleteProduct(id: Int) =
        safeApiCallMessage { api.deleteProduct(id) }

    //Admin: kategori
    suspend fun saveCategory(categoryId: Int?, name: String, description: String) = safeApiCall {
        val body = CategoryRequest(name, description)
        if (categoryId == null) api.addCategory(body)
        else api.updateCategory(categoryId, body)
    }

    suspend fun deleteCategory(id: Int) =
        safeApiCallMessage { api.deleteCategory(id) }
}
