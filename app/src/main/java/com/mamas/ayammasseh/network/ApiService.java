package com.mamas.ayammasseh.network;

import com.mamas.ayammasseh.models.ApiResponse;
import com.mamas.ayammasseh.models.CartData;
import com.mamas.ayammasseh.models.Category;
import com.mamas.ayammasseh.models.Order;
import com.mamas.ayammasseh.models.Product;
import com.mamas.ayammasseh.models.User;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface ApiService {

    // Auth
    @POST("api/auth/register.php")
    Call<ApiResponse<Object>> register(@Body Map<String, String> body);

    @POST("api/auth/login.php")
    Call<ApiResponse<User>> login(@Body Map<String, String> body);

    @POST("api/auth/logout.php")
    Call<ApiResponse<Object>> logout(@Header("Authorization") String token);

    @GET("api/auth/profile.php")
    Call<ApiResponse<User>> getProfile(@Header("Authorization") String token);

    @PUT("api/auth/update_profile.php")
    Call<ApiResponse<User>> updateProfile(@Header("Authorization") String token, @Body Map<String, String> body);

    @Multipart
    @POST("api/auth/update_avatar.php")
    Call<ApiResponse<Map<String, String>>> updateAvatar(
            @Header("Authorization") String token,
            @Part MultipartBody.Part avatar
    );

    // Products
    @GET("api/products/products.php")
    Call<ApiResponse<List<Product>>> getProducts();

    @GET("api/products/product_detail.php")
    Call<ApiResponse<Product>> getProductDetail(@Query("id") int id);

    @GET("api/products/categories.php")
    Call<ApiResponse<List<Category>>> getCategories();

    @GET("api/products/search_products.php")
    Call<ApiResponse<List<Product>>> searchProducts(@Query("keyword") String keyword);

    @GET("api/products/filter_products.php")
    Call<ApiResponse<List<Product>>> filterProducts(@Query("category_id") String categoryId, @Query("sort") String sort);

    // Admin Add Product
    @Multipart
    @POST("api/admin/add_product.php")
    Call<ApiResponse<Object>> addProduct(
            @Header("Authorization") String token,
            @Part("category_id") RequestBody categoryId,
            @Part("product_name") RequestBody productName,
            @Part("description") RequestBody description,
            @Part("price") RequestBody price,
            @Part("stock") RequestBody stock,
            @Part MultipartBody.Part image
    );

    // Admin Orders
    @GET("api/admin/orders.php")
    Call<ApiResponse<List<Order>>> getAdminOrders(@Header("Authorization") String token);

    @POST("api/admin/update_order_status.php")
    Call<ApiResponse<Object>> updateOrderStatus(@Header("Authorization") String token, @Body Map<String, String> body);

    // Cart
    @GET("api/cart/cart.php")
    Call<ApiResponse<CartData>> getCart(@Header("Authorization") String token);

    @POST("api/cart/add_to_cart.php")
    Call<ApiResponse<Object>> addToCart(@Header("Authorization") String token, @Body Map<String, Object> body);

    @PUT("api/cart/update_cart.php")
    Call<ApiResponse<Object>> updateCart(@Header("Authorization") String token, @Body Map<String, Object> body);

    @POST("api/cart/remove_from_cart.php")
    Call<ApiResponse<Object>> removeFromCart(@Header("Authorization") String token, @Body Map<String, Object> body);

    // Orders
    @POST("api/orders/checkout.php")
    Call<ApiResponse<Map<String, Object>>> checkout(@Header("Authorization") String token, @Body Map<String, String> body);

    @GET("api/orders/orders.php")
    Call<ApiResponse<List<Order>>> getOrders(@Header("Authorization") String token);

    @GET("api/orders/order_detail.php")
    Call<ApiResponse<Order>> getOrderDetail(@Header("Authorization") String token, @Query("id") int id);
}
