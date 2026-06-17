package com.android.recipecookingapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.android.recipecookingapp.controller.AuthController;
import com.android.recipecookingapp.databinding.ActivityLoginBinding;
import com.android.recipecookingapp.utils.Constants;
import com.android.recipecookingapp.utils.SharedPrefManager;

public class LoginActivity extends BaseActivity {
    private static final String TAG = "CookGuide_Login";
    private ActivityLoginBinding binding;
    private AuthController authController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authController = new AuthController();
        Log.d(TAG, "onCreate — FirebaseAuth currentUser: "
            + (FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getEmail() : "null"));

        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.btnLogin.setOnClickListener(v -> handleLogin());
        binding.tvForgotPassword.setOnClickListener(v ->
            startActivity(new Intent(this, ForgotPasswordActivity.class)));
        binding.tvRegister.setOnClickListener(v ->
            startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void handleLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        Log.d(TAG, "handleLogin() — email=" + email + " passwordLen=" + password.length());

        if (email.isEmpty()) { binding.etEmail.setError("Vui lòng nhập email"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Email không hợp lệ"); return;
        }
        if (password.isEmpty()) { binding.etPassword.setError("Vui lòng nhập mật khẩu"); return; }

        showLoading(true);

        authController.login(email, password, new AuthController.AuthCallback() {
            @Override
            public void onSuccess() {
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                Log.d(TAG, "onSuccess — saving session, uid="
                    + (user != null ? user.getUid() : "null")
                    + " displayName=" + (user != null ? user.getDisplayName() : "null"));

                if (user != null) {
                    SharedPrefManager.getInstance(LoginActivity.this)
                        .saveLoginState(user.getUid(), user.getEmail(),
                            user.getDisplayName() != null ? user.getDisplayName() : "");
                    Log.d(TAG, "session saved — checking role for uid=" + user.getUid());
                }
                showLoading(false);
                navigateByRole(user);
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e(TAG, "onFailure — " + errorMessage);
                showLoading(false);
                Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void navigateByRole(FirebaseUser user) {
        if (user == null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS)
            .child(user.getUid()).child("role")
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    String role = snapshot.getValue(String.class);
                    Log.d(TAG, "navigateByRole: role=" + role);
                    if ("admin".equals(role)) {
                        startActivity(new Intent(LoginActivity.this, AdminMainActivity.class));
                    } else {
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    }
                    finish();
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "navigateByRole cancelled: " + error.getMessage());
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                }
            });
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!isLoading);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
