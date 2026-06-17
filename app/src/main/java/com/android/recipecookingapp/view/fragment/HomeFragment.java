package com.android.recipecookingapp.view.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.android.recipecookingapp.adapter.BannerAdapter;
import com.android.recipecookingapp.adapter.CategoryAdapter;
import com.android.recipecookingapp.adapter.RecipeAdapter;
import com.android.recipecookingapp.adapter.RecipeCardAdapter;
import com.android.recipecookingapp.controller.RecipeController;
import com.android.recipecookingapp.databinding.FragmentHomeBinding;
import com.android.recipecookingapp.model.Category;
import com.android.recipecookingapp.model.Recipe;
import com.android.recipecookingapp.utils.Constants;
import com.android.recipecookingapp.view.activity.CategoryDetailActivity;
import com.android.recipecookingapp.view.activity.RecipeDetailActivity;

public class HomeFragment extends Fragment {
    private static final String TAG = "CookGuide_Home";
    private FragmentHomeBinding binding;
    private BannerAdapter bannerAdapter;
    private CategoryAdapter categoryAdapter;
    private RecipeCardAdapter newRecipesAdapter;
    private RecipeCardAdapter hotWeekAdapter;
    private RecipeAdapter popularAdapter;
    private RecipeController recipeController;
    private Handler autoSlideHandler;
    private Runnable autoSlideRunnable;

    private final List<Recipe> bannerList = new ArrayList<>();
    private final List<Category> categoryList = new ArrayList<>();
    private final List<Recipe> newRecipesList = new ArrayList<>();
    private final List<Recipe> hotWeekList = new ArrayList<>();
    private final List<Recipe> popularList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        recipeController = new RecipeController();
        setupBanner();
        setupCategory();
        setupNewRecipes();
        setupHotWeekRecipes();
        setupPopularRecipes();
        loadData();
        binding.tvSeeAll.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(com.android.recipecookingapp.R.id.fragmentContainer, new AllRecipesFragment())
                    .commit();
        });
        return binding.getRoot();
    }

    private void setupBanner() {
        bannerAdapter = new BannerAdapter(bannerList, recipe -> {
            Intent intent = new Intent(requireActivity(), RecipeDetailActivity.class);
            intent.putExtra(Constants.KEY_RECIPE_ID, recipe.getId());
            startActivity(intent);
        });
        binding.viewPagerBanner.setAdapter(bannerAdapter);
        binding.circleIndicator.setViewPager(binding.viewPagerBanner);

        autoSlideHandler = new Handler(Looper.getMainLooper());
        autoSlideRunnable = new Runnable() {
            @Override
            public void run() {
                if (binding == null) return;
                int current = binding.viewPagerBanner.getCurrentItem();
                int total = bannerAdapter.getItemCount();
                if (total > 0) {
                    binding.viewPagerBanner.setCurrentItem(current < total - 1 ? current + 1 : 0);
                }
                autoSlideHandler.postDelayed(this, Constants.AUTO_SLIDE_DELAY);
            }
        };
        autoSlideHandler.postDelayed(autoSlideRunnable, Constants.AUTO_SLIDE_DELAY);
    }

    private void setupCategory() {
        categoryAdapter = new CategoryAdapter(categoryList, category -> {
            Intent intent = new Intent(requireActivity(), CategoryDetailActivity.class);
            intent.putExtra(Constants.KEY_CATEGORY_ID, category.getId());
            intent.putExtra(Constants.KEY_CATEGORY_NAME, category.getName());
            startActivity(intent);
        });
        binding.rvCategory.setLayoutManager(new GridLayoutManager(requireContext(), 4));
        binding.rvCategory.setAdapter(categoryAdapter);
    }

    private void setupNewRecipes() {
        newRecipesAdapter = new RecipeCardAdapter(newRecipesList, recipe -> {
            Intent intent = new Intent(requireActivity(), RecipeDetailActivity.class);
            intent.putExtra(Constants.KEY_RECIPE_ID, recipe.getId());
            startActivity(intent);
        });
        binding.rvNewRecipes.setLayoutManager(
            new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvNewRecipes.setAdapter(newRecipesAdapter);
    }

    private void setupHotWeekRecipes() {
        hotWeekAdapter = new RecipeCardAdapter(hotWeekList, recipe -> {
            Intent intent = new Intent(requireActivity(), RecipeDetailActivity.class);
            intent.putExtra(Constants.KEY_RECIPE_ID, recipe.getId());
            startActivity(intent);
        });
        binding.rvHotWeekRecipes.setLayoutManager(
            new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvHotWeekRecipes.setAdapter(hotWeekAdapter);
    }

    private void setupPopularRecipes() {
        popularAdapter = new RecipeAdapter(popularList, recipe -> {
            Intent intent = new Intent(requireActivity(), RecipeDetailActivity.class);
            intent.putExtra(Constants.KEY_RECIPE_ID, recipe.getId());
            startActivity(intent);
        });
        binding.rvPopularRecipes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPopularRecipes.setAdapter(popularAdapter);
    }

    private void loadData() {
        // Banner: featured recipes sorted by ratingAvg descending
        Log.d(TAG, "loadData: querying featured recipes...");
        FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES)
                .orderByChild("isFeatured").equalTo(true)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Log.d(TAG, "banner onDataChange: count=" + snapshot.getChildrenCount());
                        if (binding == null) return;
                        bannerList.clear();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            Recipe recipe = child.getValue(Recipe.class);
                            if (recipe != null) {
                                recipe.setId(child.getKey());
                                bannerList.add(recipe);
                            }
                        }
                        bannerList.sort((a, b) -> Double.compare(b.getRatingAvg(), a.getRatingAvg()));
                        if (bannerList.size() > Constants.BANNER_LIMIT) {
                            bannerList.subList(Constants.BANNER_LIMIT, bannerList.size()).clear();
                        }
                        Log.d(TAG, "banner loaded: " + bannerList.size() + " items");
                        bannerAdapter.notifyDataSetChanged();
                        binding.circleIndicator.setViewPager(binding.viewPagerBanner);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "banner onCancelled: " + error.getCode() + " — " + error.getMessage());
                    }
                });

        // Categories
        Log.d(TAG, "loadData: querying categories...");
        FirebaseDatabase.getInstance().getReference(Constants.DB_CATEGORIES)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Log.d(TAG, "categories onDataChange: count=" + snapshot.getChildrenCount());
                        if (binding == null) return;
                        categoryList.clear();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            Category cat = child.getValue(Category.class);
                            if (cat != null) {
                                cat.setId(child.getKey());
                                categoryList.add(cat);
                            }
                        }
                        Log.d(TAG, "categories loaded: " + categoryList.size() + " items");
                        categoryAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "categories onCancelled: " + error.getCode() + " — " + error.getMessage());
                    }
                });

        // New recipes: most recently added
        recipeController.getNewRecipes(recipes -> {
            if (binding == null) return;
            newRecipesList.clear();
            newRecipesList.addAll(recipes);
            newRecipesAdapter.notifyDataSetChanged();
        });

        // Hot this week: highest weeklyViewCount
        recipeController.getHotWeekRecipes(recipes -> {
            if (binding == null) return;
            hotWeekList.clear();
            hotWeekList.addAll(recipes);
            hotWeekAdapter.notifyDataSetChanged();
        });

        // Popular recipes: highest viewCount first
        Log.d(TAG, "loadData: querying popular recipes...");
        FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES)
                .orderByChild("viewCount").limitToLast(Constants.POPULAR_LIMIT)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Log.d(TAG, "popular onDataChange: count=" + snapshot.getChildrenCount());
                        if (binding == null) return;
                        popularList.clear();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            Recipe recipe = child.getValue(Recipe.class);
                            if (recipe != null) {
                                recipe.setId(child.getKey());
                                popularList.add(recipe);
                            }
                        }
                        Collections.reverse(popularList);
                        Log.d(TAG, "popular loaded: " + popularList.size() + " items");
                        popularAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(TAG, "popular onCancelled: " + error.getCode() + " — " + error.getMessage());
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (autoSlideHandler != null) autoSlideHandler.removeCallbacks(autoSlideRunnable);
        binding = null;
    }
}
