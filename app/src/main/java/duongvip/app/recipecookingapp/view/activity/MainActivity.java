package duongvip.app.recipecookingapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import duongvip.app.recipecookingapp.R;
import duongvip.app.recipecookingapp.controller.AuthController;
import duongvip.app.recipecookingapp.databinding.ActivityMainBinding;
import duongvip.app.recipecookingapp.utils.SharedPrefManager;
import duongvip.app.recipecookingapp.view.fragment.AllRecipesFragment;
import duongvip.app.recipecookingapp.view.fragment.FavoriteFragment;
import duongvip.app.recipecookingapp.view.fragment.FeedbackFragment;
import duongvip.app.recipecookingapp.view.fragment.HistoryFragment;
import duongvip.app.recipecookingapp.view.fragment.HomeFragment;
import duongvip.app.recipecookingapp.view.fragment.ProfileFragment;
import duongvip.app.recipecookingapp.view.fragment.SearchFragment;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private ActionBarDrawerToggle drawerToggle;
    private AuthController authController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authController = new AuthController();
        setupToolbar();
        setupDrawer();
        setupNavigation();
        loadUserInfoToHeader();

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
            binding.navigationView.setCheckedItem(R.id.nav_home);
        }
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
    }

    private void setupDrawer() {
        drawerToggle = new ActionBarDrawerToggle(
            this, binding.drawerLayout, binding.toolbar,
            R.string.drawer_open, R.string.drawer_close);
        binding.drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();
    }

    private void setupNavigation() {
        binding.navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragment = null;

            if (id == R.id.nav_home) fragment = new HomeFragment();
            else if (id == R.id.nav_all_recipes) fragment = new AllRecipesFragment();
            else if (id == R.id.nav_favorite) fragment = new FavoriteFragment();
            else if (id == R.id.nav_history) fragment = new HistoryFragment();
            else if (id == R.id.nav_feedback) fragment = new FeedbackFragment();
            else if (id == R.id.nav_profile) fragment = new ProfileFragment();
            else if (id == R.id.nav_logout) {
                showLogoutDialog();
                return true;
            }

            if (fragment != null) loadFragment(fragment);
            binding.drawerLayout.closeDrawers();
            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit();
    }

    private void loadUserInfoToHeader() {
        android.view.View headerView = binding.navigationView.getHeaderView(0);
        TextView tvName = headerView.findViewById(R.id.navHeaderName);
        TextView tvEmail = headerView.findViewById(R.id.navHeaderEmail);

        SharedPrefManager pref = SharedPrefManager.getInstance(this);
        tvName.setText(pref.getUserName());
        tvEmail.setText(pref.getUserEmail());
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Đăng xuất")
            .setMessage(R.string.confirm_logout)
            .setPositiveButton("Đăng xuất", (dialog, which) -> {
                authController.logout(this);
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_search) {
            loadFragment(new SearchFragment());
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
