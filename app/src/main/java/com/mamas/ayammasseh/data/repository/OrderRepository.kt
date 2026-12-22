package com.mamas.ayammasseh.data.repository

import com.mamas.ayammasseh.data.model.*
import com.mamas.ayammasseh.data.remote.ApiClient
import okhttp3.MultipartBody

class OrderRepository : BaseRepository() {

    private val api = ApiClient.service

    //Keranjang
    suspend fun getCart() =
        safeApiCall { api.getCart() }

    suspend fun addToCart(productId: Int, quantity: Int, notes: String) =
        safeApiCallMessage { api.addToCart(AddToCartRequest(productId, quantity, notes)) }

    suspend fun updateCart(cartItemId: Int, quantity: Int) =
        safeApiCallMessage { api.updateCart(cartItemId, UpdateCartRequest(quantity)) }

    suspend fun removeFromCart(cartItemId: Int) =
        safeApiCallMessage { api.removeFromCart(cartItemId) }

    //Pesanan customer
    suspend fun checkout(request: CheckoutRequest) =
        safeApiCall { api.checkout(request) }

    suspend fun getMyOrders() =
        safeApiCall { api.getMyOrders() }

    suspend fun getOrderDetail(id: Int) =
        safeApiCall { api.getOrderDetail(id) }

    suspend fun cancelOrder(id: Int) =
        safeApiCall { api.cancelOrder(id) }

    //Pembayaran
    suspend fun getPaymentInfo() =
        safeApiCall { api.getPaymentInfo() }

    suspend fun uploadPayment(orderId: Int, image: MultipartBody.Part) =
        safeApiCall { api.uploadPayment(orderId, image) }

    //Admin
    suspend fun getDashboard() =
        safeApiCall { api.getDashboard() }

    suspend fun getAllOrders(status: String?, keyword: String?) =
        safeApiCall { api.getAllOrders(status, keyword) }

    suspend fun verifyPayment(orderId: Int, accept: Boolean, note: String) =
        safeApiCall { api.verifyPayment(orderId, VerifyPaymentRequest(if (accept) "terima" else "tolak", note)) }

    suspend fun updateOrderStatus(orderId: Int, status: String) =
        safeApiCall { api.updateOrderStatus(orderId, UpdateStatusRequest(status)) }
}
