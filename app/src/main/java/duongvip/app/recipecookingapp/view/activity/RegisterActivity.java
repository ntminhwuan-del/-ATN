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
import duongvip.app.recipecookingapp.databinding.ActivityRegisterBinding;
import duongvip.app.recipecookingapp.utils.SharedPrefManager;

public class RegisterActivity extends AppCompatActivity {
    private static final String TAG = "CookGuide_Register";
    private ActivityRegisterBinding binding;
    private AuthController authController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authController = new AuthController();
        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.btnRegister.setOnClickListener(v -> handleRegister());
        binding.tvLogin.setOnClickListener(v -> finish());
    }

    private void handleRegister() {
        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();

        Log.d(TAG, "handleRegister() — email=" + email + " name=" + name);

        if (name.isEmpty()) { binding.etName.setError("Vui lòng nhập họ tên"); return; }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Email không hợp lệ"); return;
        }
        if (password.length() < 6) { binding.etPassword.setError("Mật khẩu phải >= 6 ký tự"); return; }
        if (!password.equals(confirmPassword)) {
            binding.etConfirmPassword.setError("Mật khẩu xác nhận không khớp"); return;
        }

        showLoading(true);
        authController.register(email, password, name, new AuthController.AuthCallback() {
            @Override
            public void onSuccess() {
                // Sau khi tạo tài khoản, Firebase Auth tự động đăng nhập user
                // → lưu session và vào thẳng MainActivity, không bắt login lại
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                Log.d(TAG, "onSuccess — uid=" + (user != null ? user.getUid() : "null"));

                if (user != null) {
                    SharedPrefManager.getInstance(RegisterActivity.this)
                        .saveLoginState(user.getUid(), user.getEmail(),
                            user.getDisplayName() != null ? user.getDisplayName() : name);
                    Log.d(TAG, "session saved — navigating to MainActivity");
                }
                showLoading(false);
                Toast.makeText(RegisterActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e(TAG, "onFailure — " + errorMessage);
                showLoading(false);
                Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnRegister.setEnabled(!isLoading);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
