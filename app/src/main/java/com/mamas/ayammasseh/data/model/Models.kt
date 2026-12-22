package com.mamas.ayammasseh.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val status: Boolean,
    val message: String,
    val data: T?
)

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val address: String?,
    val role: String,
    @SerializedName("avatar_url") val avatarUrl: String?,
    val token: String?
)

data class Category(
    val id: Int,
    @SerializedName("category_name") val categoryName: String,
    val description: String?,
    @SerializedName("product_count") val productCount: Int
)

data class Product(
    val id: Int,
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("category_name") val categoryName: String?,
    @SerializedName("product_name") val productName: String,
    val description: String?,
    val price: Double,
    val stock: Int,
    @SerializedName("is_available") val isAvailable: Boolean,
    @SerializedName("image_url") val imageUrl: String?
)

data class CartItem(
    @SerializedName("cart_item_id") val cartItemId: Int,
    @SerializedName("product_id") val productId: Int,
    @SerializedName("product_name") val productName: String,
    val price: Double,
    val quantity: Int,
    val subtotal: Double,
    val stock: Int,
    val notes: String?,
    @SerializedName("image_url") val imageUrl: String?
)

data class CartData(
    val items: List<CartItem>,
    @SerializedName("total_price") val totalPrice: Double
)

data class Order(
    val id: Int,
    @SerializedName("order_number") val orderNumber: String,
    @SerializedName("total_price") val totalPrice: Double,
    @SerializedName("order_type") val orderType: String,
    @SerializedName("delivery_address") val deliveryAddress: String?,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("order_status") val orderStatus: String,
    val notes: String?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("customer_name") val customerName: String?,
    @SerializedName("customer_phone") val customerPhone: String?,
    @SerializedName("item_count") val itemCount: Int,
    // dua field di bawah hanya ada di detail pesanan
    val items: List<OrderItem>?,
    val payment: Payment?
)

data class OrderItem(
    val id: Int,
    @SerializedName("product_name") val productName: String,
    val price: Double,
    val quantity: Int,
    val subtotal: Double,
    val notes: String?
)

data class Payment(
    val id: Int,
    val amount: Double,
    @SerializedName("proof_image_url") val proofImageUrl: String?,
    @SerializedName("payment_status") val paymentStatus: String,
    @SerializedName("admin_note") val adminNote: String?
)

data class PaymentInfo(
    @SerializedName("bank_name") val bankName: String,
    @SerializedName("account_number") val accountNumber: String,
    @SerializedName("account_name") val accountName: String,
    @SerializedName("qris_image_url") val qrisImageUrl: String?
)

data class Dashboard(
    @SerializedName("orders_today") val ordersToday: Int,
    @SerializedName("waiting_verification") val waitingVerification: Int,
    @SerializedName("in_progress") val inProgress: Int,
    @SerializedName("revenue_today") val revenueToday: Double,
    @SerializedName("low_stock_products") val lowStockProducts: Int
)
