package com.android.recipecookingapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;

import androidx.fragment.app.Fragment;
import com.android.recipecookingapp.R;
import com.android.recipecookingapp.controller.AuthController;
import com.android.recipecookingapp.databinding.ActivityAdminMainBinding;
import com.android.recipecookingapp.utils.SharedPrefManager;
import com.android.recipecookingapp.view.fragment.admin.DashboardFragment;
import com.android.recipecookingapp.view.fragment.admin.FeedbackListFragment;
import com.android.recipecookingapp.view.fragment.admin.ManageCategoryFragment;
import com.android.recipecookingapp.view.fragment.admin.ManageRecipeFragment;
import com.android.recipecookingapp.view.fragment.admin.ManageUserFragment;
import com.android.recipecookingapp.view.fragment.admin.RatingListFragment;

public class AdminMainActivity extends BaseActivity {
    private static final String TAG = "CookGuide_AdminMain";
    private ActivityAdminMainBinding binding;
    private ActionBarDrawerToggle drawerToggle;
    private AuthController authController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authController = new AuthController();
        setupToolbar();
        setupDrawer();
        setupNavigation();
        loadAdminInfoToHeader();

        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
            binding.navigationView.setCheckedItem(R.id.nav_admin_dashboard);
            setTitle("Tổng quan");
        }
        Log.d(TAG, "AdminMainActivity created");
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
            String title = "";

            if (id == R.id.nav_admin_dashboard) {
                fragment = new DashboardFragment();
                title = "Tổng quan";
            } else if (id == R.id.nav_admin_recipes) {
                fragment = new ManageRecipeFragment();
                title = "Quản lý món ăn";
            } else if (id == R.id.nav_admin_categories) {
                fragment = new ManageCategoryFragment();
                title = "Quản lý danh mục";
            } else if (id == R.id.nav_admin_users) {
                fragment = new ManageUserFragment();
                title = "Quản lý tài khoản";
            } else if (id == R.id.nav_admin_ratings) {
                fragment = new RatingListFragment();
                title = "Đánh giá";
            } else if (id == R.id.nav_admin_feedbacks) {
                fragment = new FeedbackListFragment();
                title = "Phản hồi";
            } else if (id == R.id.nav_admin_logout) {
                showLogoutDialog();
                return true;
            }

            if (fragment != null) {
                loadFragment(fragment);
                setTitle(title);
            }
            binding.drawerLayout.closeDrawers();
            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit();
    }

    private void loadAdminInfoToHeader() {
        android.view.View headerView = binding.navigationView.getHeaderView(0);
        TextView tvTitle = headerView.findViewById(R.id.navAdminTitle);
        TextView tvEmail = headerView.findViewById(R.id.navAdminEmail);

        SharedPrefManager pref = SharedPrefManager.getInstance(this);
        tvTitle.setText(pref.getUserName().isEmpty() ? "Admin" : pref.getUserName());
        tvEmail.setText(pref.getUserEmail());
        Log.d(TAG, "loadAdminInfo: name=" + pref.getUserName() + " email=" + pref.getUserEmail());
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
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
