package com.mamas.ayammasseh.activities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.mamas.ayammasseh.R;
import com.mamas.ayammasseh.adapters.OrderDetailAdapter;
import com.mamas.ayammasseh.models.ApiResponse;
import com.mamas.ayammasseh.models.Order;
import com.mamas.ayammasseh.network.ApiClient;
import com.mamas.ayammasseh.utils.SessionManager;
import java.text.NumberFormat;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderDetailActivity extends AppCompatActivity {

    private TextView tvOrderNumber, tvOrderDate, tvOrderStatus, tvDeliveryAddress, tvPaymentMethod, tvOrderTotal;
    private RecyclerView rvOrderItems;
    private ImageView btnBack;
    private SessionManager sessionManager;
    private OrderDetailAdapter detailAdapter;
    private int orderId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        sessionManager = new SessionManager(this);
        orderId = getIntent().getIntExtra("order_id", -1);

        if (orderId == -1) {
            finish();
            return;
        }

        tvOrderNumber = findViewById(R.id.tvOrderNumber);
        tvOrderDate = findViewById(R.id.tvOrderDate);
        tvOrderStatus = findViewById(R.id.tvOrderStatus);
        tvDeliveryAddress = findViewById(R.id.tvDeliveryAddress);
        tvPaymentMethod = findViewById(R.id.tvPaymentMethod);
        tvOrderTotal = findViewById(R.id.tvOrderTotal);
        rvOrderItems = findViewById(R.id.rvOrderItems);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        loadOrderDetail();
    }

    private void loadOrderDetail() {
        String token = "Bearer " + sessionManager.getToken();
        ApiClient.getApiService().getOrderDetail(token, orderId).enqueue(new Callback<ApiResponse<Order>>() {
            @Override
            public void onResponse(Call<ApiResponse<Order>> call, Response<ApiResponse<Order>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    Order order = response.body().getData();
                    tvOrderNumber.setText(order.getOrderNumber());
                    tvOrderDate.setText(order.getCreatedAt());
                    tvOrderStatus.setText(order.getOrderStatus());
                    tvDeliveryAddress.setText(order.getDeliveryAddress());
                    tvPaymentMethod.setText(order.getPaymentMethod());

                    Locale localeID = new Locale("in", "ID");
                    NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
                    tvOrderTotal.setText(formatRupiah.format(order.getTotalPrice()).replace(",00", ""));

                    if (order.getItems() != null) {
                        detailAdapter = new OrderDetailAdapter(OrderDetailActivity.this, order.getItems());
                        rvOrderItems.setAdapter(detailAdapter);
                    }
                } else {
                    Toast.makeText(OrderDetailActivity.this, "Gagal memuat detail struk", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Order>> call, Throwable t) {
                Toast.makeText(OrderDetailActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
