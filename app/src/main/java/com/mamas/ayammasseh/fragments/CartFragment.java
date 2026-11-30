package com.mamas.ayammasseh.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.mamas.ayammasseh.R;
import com.mamas.ayammasseh.activities.CheckoutActivity;
import com.mamas.ayammasseh.adapters.CartAdapter;
import com.mamas.ayammasseh.models.ApiResponse;
import com.mamas.ayammasseh.models.CartData;
import com.mamas.ayammasseh.models.CartItem;
import com.mamas.ayammasseh.network.ApiClient;
import com.mamas.ayammasseh.utils.SessionManager;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartFragment extends Fragment implements CartAdapter.CartActionListener {

    private RecyclerView rvCartItems;
    private TextView tvTotalPrice;
    private MaterialButton btnCheckout;
    private CartAdapter cartAdapter;
    private List<CartItem> cartItemList = new ArrayList<>();
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        sessionManager = new SessionManager(requireContext());
        rvCartItems = view.findViewById(R.id.rvCartItems);
        tvTotalPrice = view.findViewById(R.id.tvTotalPrice);
        btnCheckout = view.findViewById(R.id.btnCheckout);

        cartAdapter = new CartAdapter(requireContext(), cartItemList, this);
        rvCartItems.setAdapter(cartAdapter);

        loadCart();

        btnCheckout.setOnClickListener(v -> {
            if (cartItemList.isEmpty()) {
                Toast.makeText(requireContext(), "Keranjang masih kosong", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(requireContext(), CheckoutActivity.class));
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCart();
    }

    private void loadCart() {
        String token = "Bearer " + sessionManager.getToken();
        ApiClient.getApiService().getCart(token).enqueue(new Callback<ApiResponse<CartData>>() {
            @Override
            public void onResponse(Call<ApiResponse<CartData>> call, Response<ApiResponse<CartData>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    CartData cartData = response.body().getData();
                    cartItemList.clear();
                    if (cartData.getItems() != null) {
                        cartItemList.addAll(cartData.getItems());
                    }
                    cartAdapter.notifyDataSetChanged();

                    Locale localeID = new Locale("in", "ID");
                    NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
                    tvTotalPrice.setText(formatRupiah.format(cartData.getTotalPrice()).replace(",00", ""));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CartData>> call, Throwable t) {
                Toast.makeText(requireContext(), "Gagal memuat keranjang", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onQuantityChanged(int cartItemId, int newQuantity) {
        String token = "Bearer " + sessionManager.getToken();
        Map<String, Object> body = new HashMap<>();
        body.put("cart_item_id", cartItemId);
        body.put("quantity", newQuantity);

        ApiClient.getApiService().updateCart(token, body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> response) {
                loadCart();
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                Toast.makeText(requireContext(), "Gagal memperbarui jumlah", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDeleteItem(int cartItemId) {
        String token = "Bearer " + sessionManager.getToken();
        Map<String, Object> body = new HashMap<>();
        body.put("cart_item_id", cartItemId);

        ApiClient.getApiService().removeFromCart(token, body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> response) {
                Toast.makeText(requireContext(), "Item dihapus", Toast.LENGTH_SHORT).show();
                loadCart();
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                Toast.makeText(requireContext(), "Gagal menghapus item", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
