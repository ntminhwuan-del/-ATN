package duongvip.app.recipecookingapp.view.activity;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import duongvip.app.recipecookingapp.controller.AuthController;
import duongvip.app.recipecookingapp.databinding.ActivityForgotPasswordBinding;

public class ForgotPasswordActivity extends AppCompatActivity {
    private ActivityForgotPasswordBinding binding;
    private AuthController authController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authController = new AuthController();
        binding.btnSendEmail.setOnClickListener(v -> handleSendEmail());
    }

    private void handleSendEmail() {
        String email = binding.etEmail.getText().toString().trim();

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Vui lòng nhập email hợp lệ");
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSendEmail.setEnabled(false);

        authController.forgotPassword(email, new AuthController.AuthCallback() {
            @Override
            public void onSuccess() {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnSendEmail.setEnabled(true);
                Toast.makeText(ForgotPasswordActivity.this,
                    "Email đặt lại mật khẩu đã được gửi!", Toast.LENGTH_LONG).show();
                finish();
            }

            @Override
            public void onFailure(String errorMessage) {
                binding.progressBar.setVisibility(View.GONE);
                binding.btnSendEmail.setEnabled(true);
                Toast.makeText(ForgotPasswordActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
