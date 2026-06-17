package com.android.recipecookingapp.controller;

import android.util.Log;
import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.android.recipecookingapp.interfaces.OnDataLoadListener;
import com.android.recipecookingapp.model.Recipe;
import com.android.recipecookingapp.utils.Constants;

public class RecipeController {
    private static final String TAG = "CookGuide_Recipe";

    public interface RecipeCallback {
        void onResult(Recipe recipe);
    }

    public RecipeController() {
        Log.d(TAG, "RecipeController init");
    }

    public void getRecipeById(String recipeId, RecipeCallback callback) {
        Log.d(TAG, "getRecipeById: recipeId=" + recipeId);
        FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES).child(recipeId)
            .addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Log.d(TAG, "getRecipeById onDataChange: exists=" + snapshot.exists() + " recipeId=" + recipeId);
                    Recipe recipe = snapshot.getValue(Recipe.class);
                    if (recipe != null) recipe.setId(snapshot.getKey());
                    callback.onResult(recipe);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "getRecipeById cancelled: " + error.getCode() + " " + error.getMessage());
                    callback.onResult(null);
                }
            });
    }

    public void incrementViewCount(String recipeId) {
        Log.d(TAG, "incrementViewCount: recipeId=" + recipeId);
        DatabaseReference recipeRef = FirebaseDatabase.getInstance()
            .getReference(Constants.DB_RECIPES).child(recipeId);

        recipeRef.child("viewCount").runTransaction(new Transaction.Handler() {
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Long count = currentData.getValue(Long.class);
                currentData.setValue(count == null ? 1 : count + 1);
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot currentData) {
                if (error != null) {
                    Log.e(TAG, "incrementViewCount error: " + error.getCode() + " " + error.getMessage());
                } else {
                    Log.d(TAG, "incrementViewCount committed=" + committed + " recipeId=" + recipeId);
                }
            }
        });

        recipeRef.child("weeklyViewCount").setValue(ServerValue.increment(1));
    }

    public void getNewRecipes(OnDataLoadListener<List<Recipe>> listener) {
        Log.d(TAG, "getNewRecipes: querying...");
        FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES)
            .orderByChild("createdAt").limitToLast(Constants.NEW_LIMIT)
            .addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    List<Recipe> list = new ArrayList<>();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        Recipe r = child.getValue(Recipe.class);
                        if (r != null) { r.setId(child.getKey()); list.add(r); }
                    }
                    Collections.reverse(list);
                    Log.d(TAG, "getNewRecipes loaded: " + list.size());
                    listener.onDataLoaded(list);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "getNewRecipes cancelled: " + error.getMessage());
                    listener.onDataLoaded(Collections.emptyList());
                }
            });
    }

    public void getHotWeekRecipes(OnDataLoadListener<List<Recipe>> listener) {
        Log.d(TAG, "getHotWeekRecipes: querying...");
        FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES)
            .orderByChild("weeklyViewCount").limitToLast(Constants.HOT_WEEK_LIMIT)
            .addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    List<Recipe> list = new ArrayList<>();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        Recipe r = child.getValue(Recipe.class);
                        if (r != null) { r.setId(child.getKey()); list.add(r); }
                    }
                    Collections.reverse(list);
                    Log.d(TAG, "getHotWeekRecipes loaded: " + list.size());
                    listener.onDataLoaded(list);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "getHotWeekRecipes cancelled: " + error.getMessage());
                    listener.onDataLoaded(Collections.emptyList());
                }
            });
    }
}
