package com.android.recipecookingapp.view.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import com.android.recipecookingapp.R;
import com.android.recipecookingapp.adapter.IngredientAdapter;
import com.android.recipecookingapp.adapter.StepAdapter;
import com.android.recipecookingapp.controller.FavoriteController;
import com.android.recipecookingapp.controller.HistoryController;
import com.android.recipecookingapp.controller.RatingController;
import com.android.recipecookingapp.controller.RecipeController;
import com.android.recipecookingapp.databinding.ActivityRecipeDetailBinding;
import com.android.recipecookingapp.model.Recipe;
import com.android.recipecookingapp.utils.Constants;

public class RecipeDetailActivity extends BaseActivity {
    private ActivityRecipeDetailBinding binding;
    private RecipeController recipeController;
    private RatingController ratingController;
    private FavoriteController favoriteController;
    private HistoryController historyController;

    private String recipeId;
    private Recipe currentRecipe;
    private boolean isFavorite = false;
    private IngredientAdapter ingredientAdapter;
    private StepAdapter stepAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRecipeDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        recipeId = getIntent().getStringExtra(Constants.KEY_RECIPE_ID);
        if (recipeId == null) { finish(); return; }

        recipeController = new RecipeController();
        ratingController = new RatingController();
        favoriteController = new FavoriteController();
        historyController = new HistoryController();

        setupToolbar();
        setupRecyclerViews();
        loadRecipeDetail();
        checkFavoriteStatus();
        loadUserRating();
        setupClickListeners();

        recipeController.incrementViewCount(recipeId);
        historyController.saveHistory(recipeId);
    }

    private void setupToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupRecyclerViews() {
        ingredientAdapter = new IngredientAdapter(new ArrayList<>());
        stepAdapter = new StepAdapter(new ArrayList<>());

        binding.rvIngredients.setLayoutManager(new LinearLayoutManager(this));
        binding.rvIngredients.setAdapter(ingredientAdapter);
        binding.rvIngredients.setNestedScrollingEnabled(false);

        binding.rvSteps.setLayoutManager(new LinearLayoutManager(this));
        binding.rvSteps.setAdapter(stepAdapter);
        binding.rvSteps.setNestedScrollingEnabled(false);
    }

    private void loadRecipeDetail() {
        recipeController.getRecipeById(recipeId, recipe -> {
            if (recipe == null) return;
            currentRecipe = recipe;
            bindRecipeData(recipe);
        });
    }

    private void bindRecipeData(Recipe recipe) {
        if (binding == null) return;
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(recipe.getName());

        binding.tvRecipeName.setText(recipe.getName());
        binding.tvCategory.setText(recipe.getCategoryName());
        binding.tvCookingTime.setText("⏱ " + recipe.getCookingTime() + " phút");
        binding.tvServings.setText("👥 " + recipe.getServings() + " người");
        binding.tvDifficulty.setText("📊 " + recipe.getDifficulty());
        binding.tvDescription.setText(recipe.getDescription());
        binding.ratingBarDisplay.setRating((float) recipe.getRatingAvg());
        binding.tvRatingCount.setText("(" + recipe.getRatingCount() + " đánh giá)");

        Glide.with(this).load(recipe.getThumbnailUrl())
            .centerCrop().placeholder(R.drawable.placeholder_food)
            .into(binding.ivThumbnail);

        if (recipe.getIngredients() != null) ingredientAdapter.updateData(recipe.getIngredients());
        if (recipe.getSteps() != null) stepAdapter.updateData(recipe.getSteps());
    }

    private void checkFavoriteStatus() {
        favoriteController.isFavorite(recipeId, success -> {
            if (binding == null) return;
            isFavorite = success;
            binding.fabFavorite.setImageResource(
                isFavorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
        });
    }

    private void loadUserRating() {
        ratingController.getUserRating(recipeId, rating -> {
            if (binding == null) return;
            if (rating != null) {
                binding.ratingBarUser.setRating(rating.getStarCount());
                binding.etComment.setText(rating.getComment());
            }
        });
    }

    private void setupClickListeners() {
        binding.btnViewGuide.setOnClickListener(v -> {
            if (currentRecipe != null && currentRecipe.getWebUrl() != null && !currentRecipe.getWebUrl().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(currentRecipe.getWebUrl()));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Không có link hướng dẫn", Toast.LENGTH_SHORT).show();
            }
        });

        binding.fabFavorite.setOnClickListener(v -> toggleFavorite());
        binding.btnSubmitRating.setOnClickListener(v -> submitRating());
    }

    private void toggleFavorite() {
        if (currentRecipe == null) return;
        if (isFavorite) {
            favoriteController.removeFavorite(recipeId, success -> {
                if (success) {
                    isFavorite = false;
                    binding.fabFavorite.setImageResource(R.drawable.ic_favorite_border);
                    Toast.makeText(this, "Đã xóa khỏi yêu thích", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            favoriteController.addFavorite(currentRecipe, success -> {
                if (success) {
                    isFavorite = true;
                    binding.fabFavorite.setImageResource(R.drawable.ic_favorite);
                    Toast.makeText(this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void submitRating() {
        float star = binding.ratingBarUser.getRating();
        String comment = binding.etComment.getText().toString().trim();
        if (star == 0) {
            Toast.makeText(this, "Vui lòng chọn số sao", Toast.LENGTH_SHORT).show();
            return;
        }

        String recipeName = currentRecipe != null ? currentRecipe.getName() : "";
        binding.btnSubmitRating.setEnabled(false);
        ratingController.submitRating(recipeId, recipeName, (int) star, comment, new RatingController.RatingCallback() {
            @Override
            public void onSuccess() {
                binding.btnSubmitRating.setEnabled(true);
                Toast.makeText(RecipeDetailActivity.this, "Gửi đánh giá thành công!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(String error) {
                binding.btnSubmitRating.setEnabled(true);
                Toast.makeText(RecipeDetailActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
