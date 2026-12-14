package com.mamas.ayammasseh.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.mamas.ayammasseh.R;
import com.mamas.ayammasseh.activities.ProductDetailActivity;
import com.mamas.ayammasseh.adapters.CategoryAdapter;
import com.mamas.ayammasseh.adapters.ProductAdapter;
import com.mamas.ayammasseh.models.ApiResponse;
import com.mamas.ayammasseh.models.Category;
import com.mamas.ayammasseh.models.Product;
import com.mamas.ayammasseh.network.ApiClient;
import com.mamas.ayammasseh.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private TextView tvUserName;
    private LinearLayout tvEmptyState;
    private TextInputEditText etSearch;
    private RecyclerView rvCategories, rvProducts;
    private SwipeRefreshLayout swipeRefresh;
    private SessionManager sessionManager;
    private ProductAdapter productAdapter;
    private CategoryAdapter categoryAdapter;
    private List<Product> productList = new ArrayList<>();
    private List<Category> categoryList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        sessionManager = new SessionManager(requireContext());

        tvUserName = view.findViewById(R.id.tvUserName);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        etSearch = view.findViewById(R.id.etSearch);
        rvCategories = view.findViewById(R.id.rvCategories);
        rvProducts = view.findViewById(R.id.rvProducts);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);

        tvUserName.setText(sessionManager.getName());

        setupRecyclerViews();
        loadCategories();
        loadProducts();

        swipeRefresh.setOnRefreshListener(() -> {
            loadCategories();
            loadProducts();
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String keyword = etSearch.getText().toString().trim();
                searchProducts(keyword);
                return true;
            }
            return false;
        });

        return view;
    }

    private void setupRecyclerViews() {
        productAdapter = new ProductAdapter(requireContext(), productList, product -> {
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra("product", product);
            startActivity(intent);
        });
        rvProducts.setAdapter(productAdapter);
        rvProducts.setNestedScrollingEnabled(false);

        categoryAdapter = new CategoryAdapter(categoryList, category -> {
            filterByCategory(String.valueOf(category.getId()));
        });
        rvCategories.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvCategories.setAdapter(categoryAdapter);
        rvCategories.setNestedScrollingEnabled(false);
    }

    private void updateProductList(List<Product> newProducts) {
        productList.clear();
        if (newProducts != null) {
            productList.addAll(newProducts);
        }
        productAdapter.notifyDataSetChanged();

        if (productList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvProducts.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvProducts.setVisibility(View.VISIBLE);
        }
    }

    private void loadCategories() {
        ApiClient.getApiService().getCategories().enqueue(new Callback<ApiResponse<List<Category>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Category>>> call, Response<ApiResponse<List<Category>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    categoryList.clear();
                    categoryList.addAll(response.body().getData());
                    categoryAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Category>>> call, Throwable t) {
            }
        });
    }

    private void loadProducts() {
        swipeRefresh.setRefreshing(true);
        ApiClient.getApiService().getProducts().enqueue(new Callback<ApiResponse<List<Product>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Product>>> call, Response<ApiResponse<List<Product>>> response) {
                swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    updateProductList(response.body().getData());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Product>>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(requireContext(), "Gagal memuat produk", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void searchProducts(String keyword) {
        ApiClient.getApiService().searchProducts(keyword).enqueue(new Callback<ApiResponse<List<Product>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Product>>> call, Response<ApiResponse<List<Product>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    updateProductList(response.body().getData());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Product>>> call, Throwable t) {
                Toast.makeText(requireContext(), "Pencarian gagal", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterByCategory(String categoryId) {
        ApiClient.getApiService().filterProducts(categoryId, "").enqueue(new Callback<ApiResponse<List<Product>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Product>>> call, Response<ApiResponse<List<Product>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    updateProductList(response.body().getData());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Product>>> call, Throwable t) {
                Toast.makeText(requireContext(), "Filter gagal", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
