package duongvip.app.recipecookingapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import duongvip.app.recipecookingapp.databinding.ActivitySplashBinding;
import duongvip.app.recipecookingapp.utils.SharedPrefManager;

public class SplashActivity extends AppCompatActivity {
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

        if (prefManager.isLoggedIn() && currentUser != null) {
            startActivity(new Intent(this, MainActivity.class));
        } else {
            prefManager.clearSession();
            startActivity(new Intent(this, LoginActivity.class));
        }
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
