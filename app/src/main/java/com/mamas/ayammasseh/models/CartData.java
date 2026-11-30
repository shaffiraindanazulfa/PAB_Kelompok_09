package com.mamas.ayammasseh.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CartData {
    @SerializedName("cart_id")
    private int cartId;

    @SerializedName("items")
    private List<CartItem> items;

    @SerializedName("total_price")
    private double totalPrice;

    public int getCartId() { return cartId; }
    public List<CartItem> getItems() { return items; }
    public double getTotalPrice() { return totalPrice; }
}
