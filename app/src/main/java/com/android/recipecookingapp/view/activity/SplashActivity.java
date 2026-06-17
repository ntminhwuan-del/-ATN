package com.android.recipecookingapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.android.recipecookingapp.databinding.ActivitySplashBinding;
import com.android.recipecookingapp.utils.Constants;
import com.android.recipecookingapp.utils.SharedPrefManager;

public class SplashActivity extends BaseActivity {
    private static final String TAG = "CookGuide_Splash";
    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        new Handler(Looper.getMainLooper()).postDelayed(this::checkLoginState, 2000);
    }

    private void checkLoginState() {
        SharedPrefManager prefManager = SharedPrefManager.getInstance(this);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        boolean isLoggedIn = prefManager.isLoggedIn();
        String savedUserId = prefManager.getUserId();
        String firebaseUid = currentUser != null ? currentUser.getUid() : "null";

        Log.d(TAG, "checkLoginState:"
            + " prefIsLoggedIn=" + isLoggedIn
            + " prefUserId=" + savedUserId
            + " firebaseUid=" + firebaseUid);

        if (isLoggedIn && currentUser != null) {
            Log.d(TAG, "→ checking role for uid=" + currentUser.getUid());
            navigateByRole(currentUser);
            return;
        } else {
            Log.d(TAG, "→ navigating to LoginActivity"
                + " (isLoggedIn=" + isLoggedIn + ", currentUser=" + (currentUser != null) + ")");
            prefManager.clearSession();
            startActivity(new Intent(this, LoginActivity.class));
        }
        finish();
    }

    private void navigateByRole(FirebaseUser user) {
        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS)
            .child(user.getUid()).child("role")
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    String role = snapshot.getValue(String.class);
                    Log.d(TAG, "navigateByRole: role=" + role);
                    if ("admin".equals(role)) {
                        startActivity(new Intent(SplashActivity.this, AdminMainActivity.class));
                    } else {
                        startActivity(new Intent(SplashActivity.this, MainActivity.class));
                    }
                    finish();
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "navigateByRole cancelled: " + error.getMessage());
                    startActivity(new Intent(SplashActivity.this, MainActivity.class));
                    finish();
                }
            });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
