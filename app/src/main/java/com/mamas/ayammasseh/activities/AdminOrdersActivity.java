package com.mamas.ayammasseh.activities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.mamas.ayammasseh.R;
import com.mamas.ayammasseh.adapters.AdminOrderAdapter;
import com.mamas.ayammasseh.models.ApiResponse;
import com.mamas.ayammasseh.models.Order;
import com.mamas.ayammasseh.network.ApiClient;
import com.mamas.ayammasseh.utils.SessionManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminOrdersActivity extends AppCompatActivity implements AdminOrderAdapter.AdminOrderListener {

    private RecyclerView rvAdminOrders;
    private ImageView btnBack;
    private AdminOrderAdapter adminOrderAdapter;
    private List<Order> orderList = new ArrayList<>();
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_orders);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Akses ditolak", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        rvAdminOrders = findViewById(R.id.rvAdminOrders);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        adminOrderAdapter = new AdminOrderAdapter(this, orderList, this);
        rvAdminOrders.setAdapter(adminOrderAdapter);

        loadAdminOrders();
    }

    private void loadAdminOrders() {
        String token = "Bearer " + sessionManager.getToken();
        ApiClient.getApiService().getAdminOrders(token).enqueue(new Callback<ApiResponse<List<Order>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Order>>> call, Response<ApiResponse<List<Order>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    orderList.clear();
                    orderList.addAll(response.body().getData());
                    adminOrderAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Order>>> call, Throwable t) {
                Toast.makeText(AdminOrdersActivity.this, "Gagal memuat pesanan masuk", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onStatusUpdate(int orderId, String newStatus) {
        String token = "Bearer " + sessionManager.getToken();
        Map<String, String> body = new HashMap<>();
        body.put("order_id", String.valueOf(orderId));
        body.put("order_status", newStatus);

        ApiClient.getApiService().updateOrderStatus(token, body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    Toast.makeText(AdminOrdersActivity.this, "Status diubah ke: " + newStatus, Toast.LENGTH_SHORT).show();
                    loadAdminOrders();
                } else {
                    Toast.makeText(AdminOrdersActivity.this, "Gagal mengubah status", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                Toast.makeText(AdminOrdersActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
