package com.android.recipecookingapp.view.fragment.admin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.ArrayList;
import java.util.List;
import com.android.recipecookingapp.adapter.AdminCategoryAdapter;
import com.android.recipecookingapp.controller.CategoryAdminController;
import com.android.recipecookingapp.databinding.FragmentManageCategoryBinding;
import com.android.recipecookingapp.model.Category;
import com.android.recipecookingapp.view.activity.AddEditCategoryActivity;
import com.android.recipecookingapp.utils.Constants;

public class ManageCategoryFragment extends Fragment {
    private static final String TAG = "CookGuide_ManageCat";
    private FragmentManageCategoryBinding binding;
    private CategoryAdminController controller;
    private AdminCategoryAdapter adapter;
    private final List<Category> categoryList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentManageCategoryBinding.inflate(inflater, container, false);
        controller = new CategoryAdminController();

        setupRecyclerView();
        loadCategories();

        binding.fabAdd.setOnClickListener(v ->
            startActivity(new Intent(requireActivity(), AddEditCategoryActivity.class)));

        return binding.getRoot();
    }

    private void setupRecyclerView() {
        adapter = new AdminCategoryAdapter(categoryList, new AdminCategoryAdapter.OnActionListener() {
            @Override
            public void onEdit(Category category) {
                Log.d(TAG, "onEdit: " + category.getId());
                Intent intent = new Intent(requireActivity(), AddEditCategoryActivity.class);
                intent.putExtra(Constants.KEY_CATEGORY_ID, category.getId());
                startActivity(intent);
            }

            @Override
            public void onDelete(Category category) {
                showDeleteDialog(category);
            }
        });
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCategories.setAdapter(adapter);
    }

    private void loadCategories() {
        controller.getAllCategories(list -> {
            if (binding == null) return;
            Log.d(TAG, "loadCategories: count=" + list.size());
            adapter.updateData(list);
        });
    }

    private void showDeleteDialog(Category category) {
        new AlertDialog.Builder(requireContext())
            .setTitle("Xoá danh mục")
            .setMessage("Xoá \"" + category.getName() + "\"?")
            .setPositiveButton("Xoá", (dialog, which) -> {
                controller.deleteCategory(category.getId(), new CategoryAdminController.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        Log.d(TAG, "deleteCategory success: " + category.getId());
                        Toast.makeText(requireContext(), "Đã xoá danh mục", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onFailure(String error) {
                        Log.e(TAG, "deleteCategory failed: " + error);
                        Toast.makeText(requireContext(), "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            })
            .setNegativeButton("Huỷ", null)
            .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        controller.removeListeners();
        binding = null;
    }
}
