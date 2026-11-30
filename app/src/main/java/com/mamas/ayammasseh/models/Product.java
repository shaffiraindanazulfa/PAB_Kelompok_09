package com.mamas.ayammasseh.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Product implements Serializable {
    @SerializedName("id")
    private int id;

    @SerializedName("category_id")
    private int categoryId;

    @SerializedName("product_name")
    private String productName;

    @SerializedName("description")
    private String description;

    @SerializedName("price")
    private double price;

    @SerializedName("image")
    private String image;

    @SerializedName("stock")
    private int stock;

    @SerializedName("is_available")
    private int isAvailable;

    @SerializedName("category_name")
    private String categoryName;

    public int getId() { return id; }
    public int getCategoryId() { return categoryId; }
    public String getProductName() { return productName; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getImage() { return image; }
    public int getStock() { return stock; }
    public int getIsAvailable() { return isAvailable; }
    public String getCategoryName() { return categoryName; }
}
