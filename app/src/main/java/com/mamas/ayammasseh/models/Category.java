package com.mamas.ayammasseh.models;

import com.google.gson.annotations.SerializedName;

public class Category {
    @SerializedName("id")
    private int id;

    @SerializedName("category_name")
    private String categoryName;

    @SerializedName("description")
    private String description;

    public int getId() { return id; }
    public String getCategoryName() { return categoryName; }
    public String getDescription() { return description; }
}
