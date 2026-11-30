package com.mamas.ayammasseh.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.mamas.ayammasseh.R;
import com.mamas.ayammasseh.fragments.CartFragment;
import com.mamas.ayammasseh.fragments.HomeFragment;
import com.mamas.ayammasseh.fragments.MenuFragment;
import com.mamas.ayammasseh.fragments.ProfileFragment;
import com.mamas.ayammasseh.models.ApiResponse;
import com.mamas.ayammasseh.models.CartData;
import com.mamas.ayammasseh.models.CartItem;
import com.mamas.ayammasseh.network.ApiClient;
import com.mamas.ayammasseh.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, new HomeFragment()).commit();
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (id == R.id.nav_menu) {
                selectedFragment = new MenuFragment();
            } else if (id == R.id.nav_cart) {
                selectedFragment = new CartFragment();
            } else if (id == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainer, selectedFragment).commit();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
    }

    public void updateCartBadge() {
        String token = "Bearer " + sessionManager.getToken();
        ApiClient.getApiService().getCart(token).enqueue(new Callback<ApiResponse<CartData>>() {
            @Override
            public void onResponse(Call<ApiResponse<CartData>> call, Response<ApiResponse<CartData>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isStatus()) {
                    CartData cartData = response.body().getData();
                    int totalItems = 0;
                    if (cartData.getItems() != null) {
                        for (CartItem item : cartData.getItems()) {
                            totalItems += item.getQuantity();
                        }
                    }

                    BadgeDrawable badge = bottomNavigationView.getOrCreateBadge(R.id.nav_cart);
                    if (totalItems > 0) {
                        badge.setVisible(true);
                        badge.setNumber(totalItems);
                    } else {
                        badge.setVisible(false);
                        badge.clearNumber();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CartData>> call, Throwable t) {
                // Ignore
            }
        });
    }
}
