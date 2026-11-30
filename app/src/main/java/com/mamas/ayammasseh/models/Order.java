package com.mamas.ayammasseh.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Order implements Serializable {
    @SerializedName("id")
    private int id;

    @SerializedName("user_id")
    private int userId;

    @SerializedName("order_number")
    private String orderNumber;

    @SerializedName("total_price")
    private double totalPrice;

    @SerializedName("delivery_address")
    private String deliveryAddress;

    @SerializedName("payment_method")
    private String paymentMethod;

    @SerializedName("order_status")
    private String orderStatus;

    @SerializedName("notes")
    private String notes;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("customer_name")
    private String customerName;

    @SerializedName("customer_phone")
    private String customerPhone;

    @SerializedName("items")
    private List<OrderItem> items;

    public int getId() { return id; }
    public String getOrderNumber() { return orderNumber != null ? orderNumber : ""; }
    public double getTotalPrice() { return totalPrice; }
    public String getDeliveryAddress() { return deliveryAddress != null ? deliveryAddress : ""; }
    public String getPaymentMethod() { return paymentMethod != null ? paymentMethod : "COD"; }
    public String getOrderStatus() { return orderStatus != null ? orderStatus : ""; }
    public String getNotes() { return notes != null ? notes : ""; }
    public String getCreatedAt() { return createdAt != null ? createdAt : ""; }
    public String getCustomerName() { return customerName != null ? customerName : "Pelanggan"; }
    public String getCustomerPhone() { return customerPhone != null ? customerPhone : "-"; }
    public List<OrderItem> getItems() { return items != null ? items : new ArrayList<>(); }
}
