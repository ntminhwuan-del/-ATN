package duongvip.app.recipecookingapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import duongvip.app.recipecookingapp.controller.AuthController;
import duongvip.app.recipecookingapp.databinding.ActivityLoginBinding;
import duongvip.app.recipecookingapp.utils.SharedPrefManager;

public class LoginActivity extends AppCompatActivity {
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
                    Log.d(TAG, "session saved — navigating to MainActivity");
                }
                showLoading(false);
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e(TAG, "onFailure — " + errorMessage);
                showLoading(false);
                Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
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
