package com.mamas.ayammasseh.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val address: String
)

data class UpdateProfileRequest(
    val name: String,
    val phone: String,
    val address: String
)

data class AddToCartRequest(
    @SerializedName("product_id") val productId: Int,
    val quantity: Int,
    val notes: String
)

data class UpdateCartRequest(
    val quantity: Int
)

data class CheckoutRequest(
    @SerializedName("order_type") val orderType: String,
    @SerializedName("delivery_address") val deliveryAddress: String,
    @SerializedName("payment_method") val paymentMethod: String,
    val notes: String
)

data class CategoryRequest(
    @SerializedName("category_name") val categoryName: String,
    val description: String
)

data class VerifyPaymentRequest(
    val action: String,          // "terima" atau "tolak"
    @SerializedName("admin_note") val adminNote: String
)

data class UpdateStatusRequest(
    @SerializedName("order_status") val orderStatus: String
)
