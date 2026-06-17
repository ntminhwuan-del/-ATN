package com.android.recipecookingapp.view.fragment.admin;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.android.recipecookingapp.adapter.RecipeAdapter;
import com.android.recipecookingapp.databinding.FragmentDashboardBinding;
import com.android.recipecookingapp.model.Recipe;
import com.android.recipecookingapp.utils.Constants;

public class DashboardFragment extends Fragment {
    private static final String TAG = "CookGuide_Dashboard";
    private FragmentDashboardBinding binding;
    private RecipeAdapter topRecipeAdapter;
    private final List<Recipe> topRecipeList = new ArrayList<>();

    // Store listener + ref pairs to remove on destroy
    private ValueEventListener recipeCountListener;
    private ValueEventListener categoryCountListener;
    private ValueEventListener userCountListener;
    private ValueEventListener feedbackCountListener;
    private ValueEventListener topRecipesListener;

    private DatabaseReference recipeRef;
    private DatabaseReference categoryRef;
    private DatabaseReference userRef;
    private DatabaseReference feedbackRef;
    private DatabaseReference topRecipesRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        setupTopRecipes();
        loadStats();
        return binding.getRoot();
    }

    private void setupTopRecipes() {
        topRecipeAdapter = new RecipeAdapter(topRecipeList, recipe ->
            Log.d(TAG, "top recipe clicked: " + recipe.getId()));
        binding.rvTopRecipes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTopRecipes.setAdapter(topRecipeAdapter);
    }

    private void loadStats() {
        recipeRef = FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES);
        categoryRef = FirebaseDatabase.getInstance().getReference(Constants.DB_CATEGORIES);
        userRef = FirebaseDatabase.getInstance().getReference(Constants.DB_USERS);
        feedbackRef = FirebaseDatabase.getInstance().getReference(Constants.DB_FEEDBACKS);
        topRecipesRef = FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES);

        recipeCountListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (binding == null) return;
                binding.tvTotalRecipes.setText(String.valueOf(snapshot.getChildrenCount()));
                Log.d(TAG, "recipes count=" + snapshot.getChildrenCount());
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "recipes count cancelled: " + error.getMessage());
            }
        };

        categoryCountListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (binding == null) return;
                binding.tvTotalCategories.setText(String.valueOf(snapshot.getChildrenCount()));
                Log.d(TAG, "categories count=" + snapshot.getChildrenCount());
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "categories count cancelled: " + error.getMessage());
            }
        };

        userCountListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (binding == null) return;
                binding.tvTotalUsers.setText(String.valueOf(snapshot.getChildrenCount()));
                Log.d(TAG, "users count=" + snapshot.getChildrenCount());
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "users count cancelled: " + error.getMessage());
            }
        };

        feedbackCountListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (binding == null) return;
                binding.tvTotalFeedbacks.setText(String.valueOf(snapshot.getChildrenCount()));
                Log.d(TAG, "feedbacks count=" + snapshot.getChildrenCount());
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "feedbacks count cancelled: " + error.getMessage());
            }
        };

        topRecipesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (binding == null) return;
                topRecipeList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Recipe recipe = child.getValue(Recipe.class);
                    if (recipe != null) {
                        recipe.setId(child.getKey());
                        topRecipeList.add(recipe);
                    }
                }
                Collections.reverse(topRecipeList);
                topRecipeAdapter.notifyDataSetChanged();
                Log.d(TAG, "top recipes loaded: " + topRecipeList.size());
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "top recipes cancelled: " + error.getMessage());
            }
        };

        recipeRef.addValueEventListener(recipeCountListener);
        categoryRef.addValueEventListener(categoryCountListener);
        userRef.addValueEventListener(userCountListener);
        feedbackRef.addValueEventListener(feedbackCountListener);
        topRecipesRef.orderByChild("viewCount").limitToLast(5)
            .addValueEventListener(topRecipesListener);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (recipeCountListener != null) recipeRef.removeEventListener(recipeCountListener);
        if (categoryCountListener != null) categoryRef.removeEventListener(categoryCountListener);
        if (userCountListener != null) userRef.removeEventListener(userCountListener);
        if (feedbackCountListener != null) feedbackRef.removeEventListener(feedbackCountListener);
        if (topRecipesListener != null) topRecipesRef.removeEventListener(topRecipesListener);
        Log.d(TAG, "onDestroyView: listeners removed");
        binding = null;
    }
}
