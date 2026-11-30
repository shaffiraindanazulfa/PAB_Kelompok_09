package com.mamas.ayammasseh.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.mamas.ayammasseh.R;
import com.mamas.ayammasseh.models.ApiResponse;
import com.mamas.ayammasseh.models.Product;
import com.mamas.ayammasseh.network.ApiClient;
import com.mamas.ayammasseh.utils.Constants;
import com.mamas.ayammasseh.utils.SessionManager;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {

    private ImageView ivDetailProduct;
    private TextView tvDetailCategory, tvDetailName, tvDetailPrice, tvDetailDescription, tvQty;
    private TextInputEditText etNotes;
    private Button btnPlus, btnMinus;
    private MaterialButton btnAddToCart;
    private Product product;
    private int quantity = 1;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        sessionManager = new SessionManager(this);
        product = (Product) getIntent().getSerializableExtra("product");

        if (product == null) {
            finish();
            return;
        }

        ivDetailProduct = findViewById(R.id.ivDetailProduct);
        tvDetailCategory = findViewById(R.id.tvDetailCategory);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailPrice = findViewById(R.id.tvDetailPrice);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        tvQty = findViewById(R.id.tvQty);
        etNotes = findViewById(R.id.etNotes);
        btnPlus = findViewById(R.id.btnPlus);
        btnMinus = findViewById(R.id.btnMinus);
        btnAddToCart = findViewById(R.id.btnAddToCart);

        tvDetailCategory.setText(product.getCategoryName());
        tvDetailName.setText(product.getProductName());
        tvDetailDescription.setText(product.getDescription());

        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        tvDetailPrice.setText(formatRupiah.format(product.getPrice()).replace(",00", ""));

        String imageUrl = Constants.BASE_URL + "uploads/products/" + product.getImage();
        Glide.with(this).load(imageUrl).placeholder(R.drawable.ic_launcher_background).into(ivDetailProduct);

        btnPlus.setOnClickListener(v -> {
            quantity++;
            tvQty.setText(String.valueOf(quantity));
        });

        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQty.setText(String.valueOf(quantity));
            }
        });

        btnAddToCart.setOnClickListener(v -> addToCart());
    }

    private void addToCart() {
        String token = "Bearer " + sessionManager.getToken();
        String notes = etNotes.getText() != null ? etNotes.getText().toString().trim() : "";

        Map<String, Object> body = new HashMap<>();
        body.put("product_id", product.getId());
        body.put("quantity", quantity);
        body.put("notes", notes);

        ApiClient.getApiService().addToCart(token, body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    Toast.makeText(ProductDetailActivity.this, "Berhasil ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(ProductDetailActivity.this, "Gagal menambahkan ke keranjang", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                Toast.makeText(ProductDetailActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
