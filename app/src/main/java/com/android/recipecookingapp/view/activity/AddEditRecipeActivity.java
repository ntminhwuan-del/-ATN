package com.android.recipecookingapp.view.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;
import com.android.recipecookingapp.R;
import com.android.recipecookingapp.controller.RecipeAdminController;
import com.android.recipecookingapp.databinding.ActivityAddEditRecipeBinding;
import com.android.recipecookingapp.model.Category;
import com.android.recipecookingapp.model.Ingredient;
import com.android.recipecookingapp.model.Recipe;
import com.android.recipecookingapp.model.Step;
import com.android.recipecookingapp.utils.Constants;

public class AddEditRecipeActivity extends BaseActivity {
    private static final String TAG = "CookGuide_AddEditRecipe";
    private ActivityAddEditRecipeBinding binding;
    private RecipeAdminController controller;
    private String editRecipeId;
    private Recipe existingRecipe;

    private final List<Category> categoryList = new ArrayList<>();
    private final List<String> categoryNames = new ArrayList<>();
    private ArrayAdapter<String> categorySpinnerAdapter;

    private final String[] difficulties = {"Dễ", "Trung bình", "Khó"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditRecipeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        controller = new RecipeAdminController();
        editRecipeId = getIntent().getStringExtra(Constants.KEY_RECIPE_ID);

        setupToolbar();
        setupDifficultySpinner();
        setupCategorySpinner();

        binding.btnAddIngredient.setOnClickListener(v -> addIngredientRow("", ""));
        binding.btnAddStep.setOnClickListener(v -> addStepRow(""));
        binding.btnSave.setOnClickListener(v -> handleSave());

        if (editRecipeId != null) {
            setTitle("Sửa món ăn");
            loadRecipeData();
        } else {
            setTitle("Thêm món ăn");
            addIngredientRow("", "");
            addStepRow("");
        }
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupDifficultySpinner() {
        ArrayAdapter<String> diffAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, difficulties);
        diffAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerDifficulty.setAdapter(diffAdapter);
    }

    private void setupCategorySpinner() {
        categorySpinnerAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, categoryNames);
        categorySpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCategory.setAdapter(categorySpinnerAdapter);

        FirebaseDatabase.getInstance().getReference(Constants.DB_CATEGORIES)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    categoryList.clear();
                    categoryNames.clear();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        Category cat = child.getValue(Category.class);
                        if (cat != null) {
                            cat.setId(child.getKey());
                            categoryList.add(cat);
                            categoryNames.add(cat.getName());
                        }
                    }
                    categorySpinnerAdapter.notifyDataSetChanged();
                    Log.d(TAG, "categories loaded: " + categoryList.size());

                    if (existingRecipe != null) {
                        selectCategoryById(existingRecipe.getCategoryId());
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "load categories cancelled: " + error.getMessage());
                }
            });
    }

    private void selectCategoryById(String categoryId) {
        for (int i = 0; i < categoryList.size(); i++) {
            if (categoryList.get(i).getId().equals(categoryId)) {
                binding.spinnerCategory.setSelection(i);
                break;
            }
        }
    }

    private void loadRecipeData() {
        Log.d(TAG, "loadRecipeData: id=" + editRecipeId);
        FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES)
            .child(editRecipeId)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    existingRecipe = snapshot.getValue(Recipe.class);
                    if (existingRecipe == null) {
                        Toast.makeText(AddEditRecipeActivity.this, "Không tìm thấy món ăn", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    existingRecipe.setId(snapshot.getKey());
                    Log.d(TAG, "loadRecipeData: loaded name=" + existingRecipe.getName());
                    populateForm(existingRecipe);
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "loadRecipeData cancelled: " + error.getMessage());
                    Toast.makeText(AddEditRecipeActivity.this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void populateForm(Recipe recipe) {
        binding.etName.setText(recipe.getName());
        binding.etThumbnailUrl.setText(recipe.getThumbnailUrl());
        binding.etDescription.setText(recipe.getDescription());
        binding.etCookingTime.setText(String.valueOf(recipe.getCookingTime()));
        binding.etServings.setText(String.valueOf(recipe.getServings()));
        binding.etWebUrl.setText(recipe.getWebUrl());
        binding.etVideoUrl.setText(recipe.getVideoUrl());
        binding.cbFeatured.setChecked(recipe.isFeatured());

        // Difficulty
        String diff = recipe.getDifficulty() != null ? recipe.getDifficulty() : "";
        for (int i = 0; i < difficulties.length; i++) {
            if (difficulties[i].equals(diff)) {
                binding.spinnerDifficulty.setSelection(i);
                break;
            }
        }

        // Category
        if (!categoryList.isEmpty()) {
            selectCategoryById(recipe.getCategoryId());
        }

        // Ingredients
        binding.llIngredients.removeAllViews();
        if (recipe.getIngredients() != null) {
            for (Ingredient ing : recipe.getIngredients()) {
                addIngredientRow(ing.getName(), ing.getAmount());
            }
        }
        if (binding.llIngredients.getChildCount() == 0) addIngredientRow("", "");

        // Steps
        binding.llSteps.removeAllViews();
        if (recipe.getSteps() != null) {
            for (Step step : recipe.getSteps()) {
                addStepRow(step.getDescription());
            }
        }
        if (binding.llSteps.getChildCount() == 0) addStepRow("");
    }

    private void addIngredientRow(String name, String amount) {
        View row = getLayoutInflater().inflate(R.layout.item_ingredient_input, binding.llIngredients, false);
        EditText etName = row.findViewById(R.id.etIngredientName);
        EditText etAmount = row.findViewById(R.id.etIngredientAmount);
        etName.setText(name);
        etAmount.setText(amount);
        row.findViewById(R.id.btnRemove).setOnClickListener(v -> {
            if (binding.llIngredients.getChildCount() > 1) {
                binding.llIngredients.removeView(row);
            }
        });
        binding.llIngredients.addView(row);
    }

    private void addStepRow(String description) {
        int stepNumber = binding.llSteps.getChildCount() + 1;
        View row = getLayoutInflater().inflate(R.layout.item_step_input, binding.llSteps, false);
        TextView tvStepNumber = row.findViewById(R.id.tvStepNumber);
        EditText etDescription = row.findViewById(R.id.etStepDescription);
        tvStepNumber.setText(String.valueOf(stepNumber));
        etDescription.setText(description);
        row.findViewById(R.id.btnRemove).setOnClickListener(v -> {
            if (binding.llSteps.getChildCount() > 1) {
                binding.llSteps.removeView(row);
                refreshStepNumbers();
            }
        });
        binding.llSteps.addView(row);
    }

    private void refreshStepNumbers() {
        for (int i = 0; i < binding.llSteps.getChildCount(); i++) {
            View row = binding.llSteps.getChildAt(i);
            TextView tvNum = row.findViewById(R.id.tvStepNumber);
            if (tvNum != null) tvNum.setText(String.valueOf(i + 1));
        }
    }

    private void handleSave() {
        String name = binding.etName.getText().toString().trim();
        String thumbnailUrl = binding.etThumbnailUrl.getText().toString().trim();
        String description = binding.etDescription.getText().toString().trim();
        String cookingTimeStr = binding.etCookingTime.getText().toString().trim();
        String servingsStr = binding.etServings.getText().toString().trim();
        String webUrl = binding.etWebUrl.getText().toString().trim();
        String videoUrl = binding.etVideoUrl.getText().toString().trim();

        if (name.isEmpty()) { binding.etName.setError("Vui lòng nhập tên món"); return; }
        if (categoryList.isEmpty()) {
            Toast.makeText(this, "Chưa tải được danh mục", Toast.LENGTH_SHORT).show();
            return;
        }

        int cookingTime = 0;
        int servings = 0;
        try {
            if (!cookingTimeStr.isEmpty()) cookingTime = Integer.parseInt(cookingTimeStr);
            if (!servingsStr.isEmpty()) servings = Integer.parseInt(servingsStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Thời gian và khẩu phần phải là số", Toast.LENGTH_SHORT).show();
            return;
        }

        int catIndex = binding.spinnerCategory.getSelectedItemPosition();
        Category selectedCategory = categoryList.get(catIndex);

        String difficulty = difficulties[binding.spinnerDifficulty.getSelectedItemPosition()];

        List<Ingredient> ingredients = collectIngredients();
        List<Step> steps = collectSteps();

        if (ingredients.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập ít nhất 1 nguyên liệu", Toast.LENGTH_SHORT).show();
            return;
        }
        if (steps.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập ít nhất 1 bước", Toast.LENGTH_SHORT).show();
            return;
        }

        Recipe recipe = existingRecipe != null ? existingRecipe : new Recipe();
        recipe.setName(name);
        recipe.setThumbnailUrl(thumbnailUrl);
        recipe.setDescription(description);
        recipe.setCookingTime(cookingTime);
        recipe.setServings(servings);
        recipe.setWebUrl(webUrl);
        recipe.setVideoUrl(videoUrl);
        recipe.setDifficulty(difficulty);
        recipe.setCategoryId(selectedCategory.getId());
        recipe.setCategoryName(selectedCategory.getName());
        recipe.setFeatured(binding.cbFeatured.isChecked());
        recipe.setIngredients(ingredients);
        recipe.setSteps(steps);

        showLoading(true);

        RecipeAdminController.ActionCallback callback = new RecipeAdminController.ActionCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "save success");
                showLoading(false);
                Toast.makeText(AddEditRecipeActivity.this,
                    editRecipeId != null ? "Đã cập nhật món ăn" : "Đã thêm món ăn",
                    Toast.LENGTH_SHORT).show();
                finish();
            }
            @Override
            public void onFailure(String error) {
                Log.e(TAG, "save failed: " + error);
                showLoading(false);
                Toast.makeText(AddEditRecipeActivity.this, "Lỗi: " + error, Toast.LENGTH_SHORT).show();
            }
        };

        if (editRecipeId != null) {
            controller.updateRecipe(recipe, callback);
        } else {
            controller.addRecipe(recipe, callback);
        }
    }

    private List<Ingredient> collectIngredients() {
        List<Ingredient> list = new ArrayList<>();
        for (int i = 0; i < binding.llIngredients.getChildCount(); i++) {
            View row = binding.llIngredients.getChildAt(i);
            EditText etName = row.findViewById(R.id.etIngredientName);
            EditText etAmount = row.findViewById(R.id.etIngredientAmount);
            String ingName = etName.getText().toString().trim();
            String ingAmount = etAmount.getText().toString().trim();
            if (!ingName.isEmpty()) {
                list.add(new Ingredient(ingName, ingAmount));
            }
        }
        return list;
    }

    private List<Step> collectSteps() {
        List<Step> list = new ArrayList<>();
        for (int i = 0; i < binding.llSteps.getChildCount(); i++) {
            View row = binding.llSteps.getChildAt(i);
            EditText etDesc = row.findViewById(R.id.etStepDescription);
            String desc = etDesc.getText().toString().trim();
            if (!desc.isEmpty()) {
                list.add(new Step(i + 1, desc));
            }
        }
        return list;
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
