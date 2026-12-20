package com.mamas.ayammasseh.data.remote

import com.mamas.ayammasseh.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    //Auth
    @POST("api/auth/register.php")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<Any>>

    @POST("api/auth/login.php")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<User>>

    @POST("api/auth/logout.php")
    suspend fun logout(): Response<ApiResponse<Any>>

    @GET("api/auth/profile.php")
    suspend fun getProfile(): Response<ApiResponse<User>>

    @PUT("api/auth/update_profile.php")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): Response<ApiResponse<User>>

    @Multipart
    @POST("api/auth/update_avatar.php")
    suspend fun updateAvatar(@Part avatar: MultipartBody.Part): Response<ApiResponse<Any>>

    //Menu & kategori
    @GET("api/products/products.php")
    suspend fun getProducts(
        @Query("keyword") keyword: String?,
        @Query("category_id") categoryId: Int?
    ): Response<ApiResponse<List<Product>>>

    @GET("api/products/product_detail.php")
    suspend fun getProductDetail(@Query("id") id: Int): Response<ApiResponse<Product>>

    @GET("api/products/categories.php")
    suspend fun getCategories(): Response<ApiResponse<List<Category>>>

    //Keranjang
    @GET("api/cart/cart.php")
    suspend fun getCart(): Response<ApiResponse<CartData>>

    @POST("api/cart/add_to_cart.php")
    suspend fun addToCart(@Body body: AddToCartRequest): Response<ApiResponse<Any>>

    @PUT("api/cart/update_cart.php")
    suspend fun updateCart(@Query("id") cartItemId: Int, @Body body: UpdateCartRequest): Response<ApiResponse<Any>>

    @DELETE("api/cart/remove_from_cart.php")
    suspend fun removeFromCart(@Query("id") cartItemId: Int): Response<ApiResponse<Any>>

    //Pesanan & pembayaran
    @POST("api/orders/checkout.php")
    suspend fun checkout(@Body body: CheckoutRequest): Response<ApiResponse<Order>>

    @GET("api/orders/orders.php")
    suspend fun getMyOrders(): Response<ApiResponse<List<Order>>>

    @GET("api/orders/order_detail.php")
    suspend fun getOrderDetail(@Query("id") id: Int): Response<ApiResponse<Order>>

    @PUT("api/orders/cancel_order.php")
    suspend fun cancelOrder(@Query("id") id: Int): Response<ApiResponse<Order>>

    @GET("api/payments/payment_info.php")
    suspend fun getPaymentInfo(): Response<ApiResponse<PaymentInfo>>

    @Multipart
    @POST("api/payments/upload_payment.php")
    suspend fun uploadPayment(
        @Query("order_id") orderId: Int,
        @Part proofImage: MultipartBody.Part
    ): Response<ApiResponse<Order>>

    //Admin
    @GET("api/admin/dashboard.php")
    suspend fun getDashboard(): Response<ApiResponse<Dashboard>>

    @GET("api/admin/orders.php")
    suspend fun getAllOrders(
        @Query("status") status: String?,
        @Query("keyword") keyword: String?
    ): Response<ApiResponse<List<Order>>>

    @PUT("api/admin/verify_payment.php")
    suspend fun verifyPayment(
        @Query("order_id") orderId: Int,
        @Body body: VerifyPaymentRequest
    ): Response<ApiResponse<Order>>

    @PUT("api/admin/update_order_status.php")
    suspend fun updateOrderStatus(
        @Query("id") orderId: Int,
        @Body body: UpdateStatusRequest
    ): Response<ApiResponse<Order>>

    @Multipart
    @POST("api/admin/add_product.php")
    suspend fun addProduct(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part?
    ): Response<ApiResponse<Product>>

    @Multipart
    @POST("api/admin/update_product.php")
    suspend fun updateProduct(
        @Query("id") id: Int,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part?
    ): Response<ApiResponse<Product>>

    @DELETE("api/admin/delete_product.php")
    suspend fun deleteProduct(@Query("id") id: Int): Response<ApiResponse<Any>>

    @POST("api/admin/add_category.php")
    suspend fun addCategory(@Body body: CategoryRequest): Response<ApiResponse<Category>>

    @PUT("api/admin/update_category.php")
    suspend fun updateCategory(@Query("id") id: Int, @Body body: CategoryRequest): Response<ApiResponse<Category>>

    @DELETE("api/admin/delete_category.php")
    suspend fun deleteCategory(@Query("id") id: Int): Response<ApiResponse<Any>>
}
