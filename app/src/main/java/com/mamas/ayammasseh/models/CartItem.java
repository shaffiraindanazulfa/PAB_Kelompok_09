package com.mamas.ayammasseh.models;

import com.google.gson.annotations.SerializedName;

public class CartItem {
    @SerializedName("cart_item_id")
    private int cartItemId;

    @SerializedName("product_id")
    private int productId;

    @SerializedName("product_name")
    private String productName;

    @SerializedName("price")
    private double price;

    @SerializedName("quantity")
    private int quantity;

    @SerializedName("subtotal")
    private double subtotal;

    @SerializedName("image")
    private String image;

    @SerializedName("notes")
    private String notes;

    public int getCartItemId() { return cartItemId; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public double getSubtotal() { return subtotal; }
    public String getImage() { return image; }
    public String getNotes() { return notes; }
}
