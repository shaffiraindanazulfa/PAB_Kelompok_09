package com.mamas.ayammasseh.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.mamas.ayammasseh.R;
import com.mamas.ayammasseh.models.ApiResponse;
import com.mamas.ayammasseh.models.Category;
import com.mamas.ayammasseh.network.ApiClient;
import com.mamas.ayammasseh.utils.SessionManager;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminAddProductActivity extends AppCompatActivity {

    private MaterialCardView cardImagePicker;
    private ImageView ivProductPreview;
    private LinearLayout layoutPlaceholder;
    private AutoCompleteTextView spinnerCategory;
    private TextInputEditText etProductName, etPrice, etStock, etDescription;
    private MaterialButton btnSaveProduct;
    private SessionManager sessionManager;
    private Uri imageUri = null;
    private List<Category> categoryList = new ArrayList<>();
    private int selectedCategoryId = -1;

    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    imageUri = uri;
                    layoutPlaceholder.setVisibility(View.GONE);
                    Glide.with(this).load(uri).into(ivProductPreview);
                }
            }
    );

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        Bitmap imageBitmap = (Bitmap) extras.get("data");
                        if (imageBitmap != null) {
                            try {
                                File file = new File(getCacheDir(), "camera_image.jpg");
                                FileOutputStream fos = new FileOutputStream(file);
                                imageBitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                                fos.flush();
                                fos.close();
                                imageUri = Uri.fromFile(file);
                                layoutPlaceholder.setVisibility(View.GONE);
                                Glide.with(this).load(imageUri).into(ivProductPreview);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_add_product);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Akses ditolak", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        cardImagePicker = findViewById(R.id.cardImagePicker);
        ivProductPreview = findViewById(R.id.ivProductPreview);
        layoutPlaceholder = findViewById(R.id.layoutPlaceholder);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etProductName = findViewById(R.id.etProductName);
        etPrice = findViewById(R.id.etPrice);
        etStock = findViewById(R.id.etStock);
        etDescription = findViewById(R.id.etDescription);
        btnSaveProduct = findViewById(R.id.btnSaveProduct);

        loadCategories();

        cardImagePicker.setOnClickListener(v -> showImageSourceDialog());
        btnSaveProduct.setOnClickListener(v -> uploadProduct());
    }

    private void showImageSourceDialog() {
        String[] options = {"Ambil Foto dari Kamera", "Pilih dari Galeri"};
        new AlertDialog.Builder(this)
                .setTitle("Pilih Sumber Foto Produk")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cameraLauncher.launch(takePictureIntent);
                    } else {
                        galleryLauncher.launch("image/*");
                    }
                })
                .show();
    }

    private void loadCategories() {
        ApiClient.getApiService().getCategories().enqueue(new Callback<ApiResponse<List<Category>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Category>>> call, Response<ApiResponse<List<Category>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    categoryList.clear();
                    categoryList.addAll(response.body().getData());
                    List<String> categoryNames = new ArrayList<>();
                    for (Category cat : categoryList) {
                        categoryNames.add(cat.getCategoryName());
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(AdminAddProductActivity.this, android.R.layout.simple_dropdown_item_1line, categoryNames);
                    spinnerCategory.setAdapter(adapter);
                    spinnerCategory.setOnItemClickListener((parent, view, position, id) -> {
                        selectedCategoryId = categoryList.get(position).getId();
                    });
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Category>>> call, Throwable t) {
                Toast.makeText(AdminAddProductActivity.this, "Gagal memuat kategori", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void uploadProduct() {
        String name = etProductName.getText() != null ? etProductName.getText().toString().trim() : "";
        String priceStr = etPrice.getText() != null ? etPrice.getText().toString().trim() : "";
        String stockStr = etStock.getText() != null ? etStock.getText().toString().trim() : "100";
        String description = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";

        if (selectedCategoryId == -1 || name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Pilih kategori, isi nama dan harga produk", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestBody catIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(selectedCategoryId));
        RequestBody nameBody = RequestBody.create(MediaType.parse("text/plain"), name);
        RequestBody descBody = RequestBody.create(MediaType.parse("text/plain"), description);
        RequestBody priceBody = RequestBody.create(MediaType.parse("text/plain"), priceStr);
        RequestBody stockBody = RequestBody.create(MediaType.parse("text/plain"), stockStr);

        MultipartBody.Part imagePart = null;
        if (imageUri != null) {
            try {
                File file = new File(getCacheDir(), "upload_image.jpg");
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                FileOutputStream outputStream = new FileOutputStream(file);
                byte[] buffer = new byte[1024];
                int read;
                while ((read = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, read);
                }
                outputStream.close();
                inputStream.close();

                RequestBody reqFile = RequestBody.create(MediaType.parse("image/*"), file);
                imagePart = MultipartBody.Part.createFormData("image", file.getName(), reqFile);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (imagePart == null) {
            Toast.makeText(this, "Pilih foto produk terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        String token = "Bearer " + sessionManager.getToken();
        ApiClient.getApiService().addProduct(token, catIdBody, nameBody, descBody, priceBody, stockBody, imagePart)
                .enqueue(new Callback<ApiResponse<Object>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                            Toast.makeText(AdminAddProductActivity.this, "Produk berhasil ditambahkan!", Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Toast.makeText(AdminAddProductActivity.this, "Gagal menambahkan produk", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                        Toast.makeText(AdminAddProductActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
