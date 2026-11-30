package com.mamas.ayammasseh.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.mamas.ayammasseh.R;
import com.mamas.ayammasseh.activities.ProductDetailActivity;
import com.mamas.ayammasseh.adapters.ProductAdapter;
import com.mamas.ayammasseh.models.ApiResponse;
import com.mamas.ayammasseh.models.Product;
import com.mamas.ayammasseh.network.ApiClient;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MenuFragment extends Fragment {

    private RecyclerView rvMenuProducts;
    private MaterialButton btnSortPriceAsc, btnSortPriceDesc;
    private ProductAdapter productAdapter;
    private List<Product> productList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_menu, container, false);

        rvMenuProducts = view.findViewById(R.id.rvMenuProducts);
        btnSortPriceAsc = view.findViewById(R.id.btnSortPriceAsc);
        btnSortPriceDesc = view.findViewById(R.id.btnSortPriceDesc);

        productAdapter = new ProductAdapter(requireContext(), productList, product -> {
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra("product", product);
            startActivity(intent);
        });
        rvMenuProducts.setAdapter(productAdapter);

        loadMenuProducts("");

        btnSortPriceAsc.setOnClickListener(v -> loadFilteredProducts("price_asc"));
        btnSortPriceDesc.setOnClickListener(v -> loadFilteredProducts("price_desc"));

        return view;
    }

    private void loadMenuProducts(String sort) {
        ApiClient.getApiService().filterProducts("", sort).enqueue(new Callback<ApiResponse<List<Product>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Product>>> call, Response<ApiResponse<List<Product>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    productList.clear();
                    productList.addAll(response.body().getData());
                    productAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Product>>> call, Throwable t) {
                Toast.makeText(requireContext(), "Gagal memuat menu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadFilteredProducts(String sort) {
        loadMenuProducts(sort);
    }
}
