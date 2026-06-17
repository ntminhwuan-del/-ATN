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
import com.android.recipecookingapp.adapter.AdminRecipeAdapter;
import com.android.recipecookingapp.controller.RecipeAdminController;
import com.android.recipecookingapp.databinding.FragmentManageRecipeBinding;
import com.android.recipecookingapp.model.Recipe;
import com.android.recipecookingapp.view.activity.AddEditRecipeActivity;
import com.android.recipecookingapp.utils.Constants;

public class ManageRecipeFragment extends Fragment {
    private static final String TAG = "CookGuide_ManageRecipe";
    private FragmentManageRecipeBinding binding;
    private RecipeAdminController controller;
    private AdminRecipeAdapter adapter;
    private final List<Recipe> recipeList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentManageRecipeBinding.inflate(inflater, container, false);
        controller = new RecipeAdminController();

        setupRecyclerView();
        loadRecipes();

        binding.fabAdd.setOnClickListener(v ->
            startActivity(new Intent(requireActivity(), AddEditRecipeActivity.class)));

        return binding.getRoot();
    }

    private void setupRecyclerView() {
        adapter = new AdminRecipeAdapter(requireContext(), recipeList, new AdminRecipeAdapter.OnActionListener() {
            @Override
            public void onEdit(Recipe recipe) {
                Log.d(TAG, "onEdit: " + recipe.getId());
                Intent intent = new Intent(requireActivity(), AddEditRecipeActivity.class);
                intent.putExtra(Constants.KEY_RECIPE_ID, recipe.getId());
                startActivity(intent);
            }

            @Override
            public void onDelete(Recipe recipe) {
                showDeleteDialog(recipe);
            }
        });
        binding.rvRecipes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecipes.setAdapter(adapter);
    }

    private void loadRecipes() {
        controller.getAllRecipes(list -> {
            if (binding == null) return;
            Log.d(TAG, "loadRecipes: count=" + list.size());
            adapter.updateData(list);
        });
    }

    private void showDeleteDialog(Recipe recipe) {
        new AlertDialog.Builder(requireContext())
            .setTitle("Xoá món ăn")
            .setMessage("Xoá \"" + recipe.getName() + "\"?")
            .setPositiveButton("Xoá", (dialog, which) -> {
                controller.deleteRecipe(recipe.getId(), new RecipeAdminController.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        Log.d(TAG, "deleteRecipe success: " + recipe.getId());
                        Toast.makeText(requireContext(), "Đã xoá món ăn", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onFailure(String error) {
                        Log.e(TAG, "deleteRecipe failed: " + error);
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
