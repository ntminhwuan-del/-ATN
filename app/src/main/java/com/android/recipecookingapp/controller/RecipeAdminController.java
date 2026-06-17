package com.android.recipecookingapp.controller;

import android.util.Log;
import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;
import com.android.recipecookingapp.interfaces.OnDataLoadListener;
import com.android.recipecookingapp.model.Recipe;
import com.android.recipecookingapp.utils.Constants;

public class RecipeAdminController {
    private static final String TAG = "CookGuide_RecipeAdmin";
    private final DatabaseReference dbRef;
    private ValueEventListener recipesListener;

    public interface ActionCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public RecipeAdminController() {
        dbRef = FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES);
        Log.d(TAG, "RecipeAdminController init");
    }

    public void removeListeners() {
        if (recipesListener != null) {
            dbRef.removeEventListener(recipesListener);
            recipesListener = null;
            Log.d(TAG, "removeListeners");
        }
    }

    public void getAllRecipes(OnDataLoadListener<List<Recipe>> listener) {
        Log.d(TAG, "getAllRecipes");
        recipesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d(TAG, "getAllRecipes onDataChange: count=" + snapshot.getChildrenCount());
                List<Recipe> list = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Recipe recipe = child.getValue(Recipe.class);
                    if (recipe != null) {
                        recipe.setId(child.getKey());
                        list.add(recipe);
                    }
                }
                list.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
                listener.onDataLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "getAllRecipes cancelled: " + error.getCode() + " " + error.getMessage());
                listener.onDataLoaded(new ArrayList<>());
            }
        };
        dbRef.addValueEventListener(recipesListener);
    }

    public void getRecipeById(String recipeId, OnDataLoadListener<Recipe> listener) {
        Log.d(TAG, "getRecipeById: " + recipeId);
        dbRef.child(recipeId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Recipe recipe = snapshot.getValue(Recipe.class);
                if (recipe != null) recipe.setId(snapshot.getKey());
                Log.d(TAG, "getRecipeById: exists=" + snapshot.exists());
                listener.onDataLoaded(recipe);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "getRecipeById cancelled: " + error.getMessage());
                listener.onDataLoaded(null);
            }
        });
    }

    public void addRecipe(Recipe recipe, ActionCallback callback) {
        String key = dbRef.push().getKey();
        if (key == null) { callback.onFailure("Không tạo được ID"); return; }
        recipe.setId(key);
        recipe.setNameLower(recipe.getName().toLowerCase());
        recipe.setCreatedAt(System.currentTimeMillis());
        recipe.setUpdatedAt(System.currentTimeMillis());
        Log.d(TAG, "addRecipe: key=" + key + " name=" + recipe.getName());
        dbRef.child(key).setValue(recipe)
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "addRecipe success: " + key);
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "addRecipe failed: " + e.getMessage());
                callback.onFailure(e.getMessage());
            });
    }

    public void updateRecipe(Recipe recipe, ActionCallback callback) {
        recipe.setNameLower(recipe.getName().toLowerCase());
        recipe.setUpdatedAt(System.currentTimeMillis());
        Log.d(TAG, "updateRecipe: id=" + recipe.getId());
        dbRef.child(recipe.getId()).setValue(recipe)
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "updateRecipe success: " + recipe.getId());
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "updateRecipe failed: " + e.getMessage());
                callback.onFailure(e.getMessage());
            });
    }

    public void deleteRecipe(String recipeId, ActionCallback callback) {
        Log.d(TAG, "deleteRecipe: id=" + recipeId);
        dbRef.child(recipeId).removeValue()
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "deleteRecipe success: " + recipeId);
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "deleteRecipe failed: " + e.getMessage());
                callback.onFailure(e.getMessage());
            });
    }
}
