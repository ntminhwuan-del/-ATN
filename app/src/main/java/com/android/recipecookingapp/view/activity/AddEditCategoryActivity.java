package com.android.recipecookingapp.view.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import androidx.annotation.NonNull;
import com.android.recipecookingapp.controller.CategoryAdminController;
import com.android.recipecookingapp.databinding.ActivityAddEditCategoryBinding;
import com.android.recipecookingapp.model.Category;
import com.android.recipecookingapp.utils.Constants;

public class AddEditCategoryActivity extends BaseActivity {
    private static final String TAG = "CookGuide_AddEditCat";
    private ActivityAddEditCategoryBinding binding;
    private CategoryAdminController controller;
    private String editCategoryId;
    private Category existingCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        controller = new CategoryAdminController();
        editCategoryId = getIntent().getStringExtra(Constants.KEY_CATEGORY_ID);

        setupToolbar();

        if (editCategoryId != null) {
            setTitle("Sửa danh mục");
            loadCategoryData();
        } else {
            setTitle("Thêm danh mục");
        }

        binding.btnSave.setOnClickListener(v -> handleSave());
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void loadCategoryData() {
        Log.d(TAG, "loadCategoryData: id=" + editCategoryId);
        FirebaseDatabase.getInstance().getReference(Constants.DB_CATEGORIES)
            .child(editCategoryId)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    existingCategory = snapshot.getValue(Category.class);
                    if (existingCategory != null) {
                        existingCategory.setId(snapshot.getKey());
                        binding.etName.setText(existingCategory.getName());
                        binding.etDescription.setText(existingCategory.getDescription());
                        binding.etImageUrl.setText(existingCategory.getImageUrl());
                        Log.d(TAG, "loadCategoryData: loaded name=" + existingCategory.getName());
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "loadCategoryData cancelled: " + error.getMessage());
                    Toast.makeText(AddEditCategoryActivity.this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void handleSave() {
        String name = binding.etName.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();
        String imageUrl = binding.etImageUrl.getText().toString().trim();

        if (name.isEmpty()) {
            binding.etName.setError("Vui lòng nhập tên danh mục");
            return;
        }

        showLoading(true);

        Category category;
        if (existingCategory != null) {
            category = existingCategory;
        } else {
            category = new Category();
            category.setCreatedAt(System.currentTimeMillis());
        }
        category.setName(name);
        category.setDescription(description);
        category.setImageUrl(imageUrl);

        CategoryAdminController.ActionCallback callback = new CategoryAdminController.ActionCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "save success");
                showLoading(false);
                Toast.makeText(AddEditCategoryActivity.this,
                    editCategoryId != null ? "Đã cập nhật danh mục" : "Đã thêm danh mục",
                    Toast.LENGTH_SHORT).show();
                finish();
            }
            @Override
            public void onFailure(String error) {
                Log.e(TAG, "save failed: " + error);
                showLoading(false);
                Toast.makeText(AddEditCategoryActivity.this, "Lỗi: " + error, Toast.LENGTH_SHORT).show();
            }
        };

        if (editCategoryId != null) {
            controller.updateCategory(category, callback);
        } else {
            controller.addCategory(category, callback);
        }
    }

    private void showLoading(boolean isLoading) {
        binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnSave.setEnabled(!isLoading);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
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
