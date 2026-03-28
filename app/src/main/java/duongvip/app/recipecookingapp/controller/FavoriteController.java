package duongvip.app.recipecookingapp.controller;

import android.util.Log;
import androidx.annotation.NonNull;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import duongvip.app.recipecookingapp.interfaces.OnDataLoadListener;
import duongvip.app.recipecookingapp.model.Favorite;
import duongvip.app.recipecookingapp.model.Recipe;
import duongvip.app.recipecookingapp.utils.Constants;

public class FavoriteController {
    private static final String TAG = "CookGuide_Favorite";
    private final String currentUserId;

    public interface ActionCallback {
        void onResult(boolean success);
    }

    public FavoriteController() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
        Log.d(TAG, "FavoriteController init: userId=" + currentUserId);
    }

    public void addFavorite(Recipe recipe, ActionCallback callback) {
        Log.d(TAG, "addFavorite: recipeId=" + recipe.getId());
        Map<String, Object> data = new HashMap<>();
        data.put("id", currentUserId + "_" + recipe.getId());
        data.put("userId", currentUserId);
        data.put("recipeId", recipe.getId());
        data.put("recipeName", recipe.getName());
        data.put("thumbnailUrl", recipe.getThumbnailUrl());
        data.put("categoryName", recipe.getCategoryName());
        data.put("addedAt", ServerValue.TIMESTAMP);

        FirebaseDatabase.getInstance().getReference(Constants.DB_FAVORITES)
            .child(currentUserId).child(recipe.getId()).setValue(data)
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "addFavorite: success recipeId=" + recipe.getId());
                callback.onResult(true);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "addFavorite: failed recipeId=" + recipe.getId() + " — " + e.getMessage());
                callback.onResult(false);
            });
    }

    public void removeFavorite(String recipeId, ActionCallback callback) {
        Log.d(TAG, "removeFavorite: recipeId=" + recipeId);
        FirebaseDatabase.getInstance().getReference(Constants.DB_FAVORITES)
            .child(currentUserId).child(recipeId).removeValue()
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "removeFavorite: success recipeId=" + recipeId);
                callback.onResult(true);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "removeFavorite: failed recipeId=" + recipeId + " — " + e.getMessage());
                callback.onResult(false);
            });
    }

    public void isFavorite(String recipeId, ActionCallback callback) {
        Log.d(TAG, "isFavorite: recipeId=" + recipeId);
        FirebaseDatabase.getInstance().getReference(Constants.DB_FAVORITES)
            .child(currentUserId).child(recipeId)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    boolean exists = snapshot.exists();
                    Log.d(TAG, "isFavorite: recipeId=" + recipeId + " exists=" + exists);
                    callback.onResult(exists);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "isFavorite cancelled: " + error.getCode() + " " + error.getMessage());
                    callback.onResult(false);
                }
            });
    }

    public void getFavoriteList(OnDataLoadListener<List<Favorite>> listener) {
        Log.d(TAG, "getFavoriteList: userId=" + currentUserId);
        FirebaseDatabase.getInstance().getReference(Constants.DB_FAVORITES)
            .child(currentUserId).orderByChild("addedAt")
            .addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Log.d(TAG, "getFavoriteList onDataChange: count=" + snapshot.getChildrenCount());
                    List<Favorite> list = new ArrayList<>();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        Favorite fav = child.getValue(Favorite.class);
                        if (fav != null) list.add(fav);
                    }
                    Collections.reverse(list);
                    listener.onDataLoaded(list);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "getFavoriteList cancelled: " + error.getCode() + " " + error.getMessage());
                    listener.onDataLoaded(new ArrayList<>());
                }
            });
    }
}
