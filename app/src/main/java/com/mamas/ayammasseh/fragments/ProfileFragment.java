package com.mamas.ayammasseh.fragments;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.mamas.ayammasseh.R;
import com.mamas.ayammasseh.activities.AdminAddProductActivity;
import com.mamas.ayammasseh.activities.AdminOrdersActivity;
import com.mamas.ayammasseh.activities.EditProfileActivity;
import com.mamas.ayammasseh.activities.LoginActivity;
import com.mamas.ayammasseh.activities.OrderHistoryActivity;
import com.mamas.ayammasseh.models.ApiResponse;
import com.mamas.ayammasseh.network.ApiClient;
import com.mamas.ayammasseh.utils.SessionManager;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Map;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private TextView tvProfileName, tvProfileEmail, tvProfilePhone, tvProfileAddress;
    private ImageView ivProfileAvatar;
    private FrameLayout layoutProfileAvatar;
    private MaterialButton btnLogout, btnOrderHistory, btnAddProduct, btnManageOrders, btnEditProfile;
    private SessionManager sessionManager;
    private Uri imageUri = null;

    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    imageUri = uri;
                    Glide.with(requireContext()).load(uri).into(ivProfileAvatar);
                    uploadAvatar(uri);
                }
            }
    );

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        Bitmap imageBitmap = (Bitmap) extras.get("data");
                        if (imageBitmap != null) {
                            try {
                                File file = new File(requireContext().getCacheDir(), "profile_camera.jpg");
                                FileOutputStream fos = new FileOutputStream(file);
                                imageBitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                                fos.flush();
                                fos.close();
                                imageUri = Uri.fromFile(file);
                                Glide.with(requireContext()).load(imageUri).into(ivProfileAvatar);
                                uploadAvatar(imageUri);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        sessionManager = new SessionManager(requireContext());

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfilePhone = view.findViewById(R.id.tvProfilePhone);
        tvProfileAddress = view.findViewById(R.id.tvProfileAddress);
        ivProfileAvatar = view.findViewById(R.id.ivProfileAvatar);
        layoutProfileAvatar = view.findViewById(R.id.layoutProfileAvatar);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnOrderHistory = view.findViewById(R.id.btnOrderHistory);
        btnAddProduct = view.findViewById(R.id.btnAddProduct);
        btnManageOrders = view.findViewById(R.id.btnManageOrders);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);

        tvProfileName.setText(sessionManager.getName());
        tvProfileEmail.setText(sessionManager.getEmail());
        tvProfilePhone.setText(sessionManager.getPhone());
        tvProfileAddress.setText(sessionManager.getAddress().isEmpty() ? "Belum diatur" : sessionManager.getAddress());

        layoutProfileAvatar.setOnClickListener(v -> showImageSourceDialog());

        if (sessionManager.isAdmin()) {
            btnAddProduct.setVisibility(View.VISIBLE);
            btnManageOrders.setVisibility(View.VISIBLE);
            btnAddProduct.setOnClickListener(v -> {
                startActivity(new Intent(requireContext(), AdminAddProductActivity.class));
            });
            btnManageOrders.setOnClickListener(v -> {
                startActivity(new Intent(requireContext(), AdminOrdersActivity.class));
            });
        } else {
            btnAddProduct.setVisibility(View.GONE);
            btnManageOrders.setVisibility(View.GONE);
        }

        btnEditProfile.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), EditProfileActivity.class));
        });

        btnOrderHistory.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), OrderHistoryActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (tvProfileName != null && sessionManager != null) {
            tvProfileName.setText(sessionManager.getName());
            tvProfileEmail.setText(sessionManager.getEmail());
            tvProfilePhone.setText(sessionManager.getPhone());
            tvProfileAddress.setText(sessionManager.getAddress().isEmpty() ? "Belum diatur" : sessionManager.getAddress());
        }
    }

    private void showImageSourceDialog() {
        String[] options = {"Ambil Foto dari Kamera", "Pilih dari Galeri"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Pilih Foto Profil")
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

    private void uploadAvatar(Uri uri) {
        try {
            File file = new File(requireContext().getCacheDir(), "upload_avatar.jpg");
            InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            FileOutputStream outputStream = new FileOutputStream(file);
            byte[] buffer = new byte[1024];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, read);
            }
            outputStream.close();
            inputStream.close();

            RequestBody reqFile = RequestBody.create(MediaType.parse("image/*"), file);
            MultipartBody.Part body = MultipartBody.Part.createFormData("avatar", file.getName(), reqFile);

            String token = "Bearer " + sessionManager.getToken();
            ApiClient.getApiService().updateAvatar(token, body).enqueue(new Callback<ApiResponse<Map<String, String>>>() {
                @Override
                public void onResponse(Call<ApiResponse<Map<String, String>>> call, Response<ApiResponse<Map<String, String>>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                        Toast.makeText(requireContext(), "Foto profil berhasil diperbarui", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(), "Gagal memperbarui foto profil", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<Map<String, String>>> call, Throwable t) {
                    Toast.makeText(requireContext(), "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
