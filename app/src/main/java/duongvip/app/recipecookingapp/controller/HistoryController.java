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
import duongvip.app.recipecookingapp.model.History;
import duongvip.app.recipecookingapp.model.Recipe;
import duongvip.app.recipecookingapp.utils.Constants;

public class HistoryController {
    private static final String TAG = "CookGuide_History";
    private final String currentUserId;

    public interface ActionCallback {
        void onResult(boolean success);
    }

    public HistoryController() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
        Log.d(TAG, "HistoryController init: userId=" + currentUserId);
    }

    public void saveHistory(String recipeId) {
        if (currentUserId.isEmpty()) {
            Log.w(TAG, "saveHistory: user not logged in, skip");
            return;
        }
        Log.d(TAG, "saveHistory: recipeId=" + recipeId);

        FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES).child(recipeId)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!snapshot.exists()) {
                        Log.w(TAG, "saveHistory: recipe not found recipeId=" + recipeId);
                        return;
                    }
                    Recipe recipe = snapshot.getValue(Recipe.class);
                    if (recipe == null) {
                        Log.w(TAG, "saveHistory: recipe getValue null recipeId=" + recipeId);
                        return;
                    }

                    Map<String, Object> data = new HashMap<>();
                    data.put("userId", currentUserId);
                    data.put("recipeId", recipeId);
                    data.put("recipeName", recipe.getName());
                    data.put("thumbnailUrl", recipe.getThumbnailUrl());
                    data.put("categoryName", recipe.getCategoryName());
                    data.put("viewedAt", ServerValue.TIMESTAMP);

                    // Use recipeId as key to avoid duplicates per user
                    FirebaseDatabase.getInstance().getReference(Constants.DB_HISTORIES)
                        .child(currentUserId).child(recipeId).setValue(data)
                        .addOnSuccessListener(unused ->
                            Log.d(TAG, "saveHistory: saved recipeId=" + recipeId))
                        .addOnFailureListener(e ->
                            Log.e(TAG, "saveHistory: failed recipeId=" + recipeId + " — " + e.getMessage()));
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "saveHistory: recipe read cancelled — " + error.getCode() + " " + error.getMessage());
                }
            });
    }

    public void getHistoryList(OnDataLoadListener<List<History>> listener) {
        Log.d(TAG, "getHistoryList: userId=" + currentUserId);
        FirebaseDatabase.getInstance().getReference(Constants.DB_HISTORIES)
            .child(currentUserId).orderByChild("viewedAt")
            .limitToLast(Constants.HISTORY_LIMIT)
            .addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Log.d(TAG, "getHistoryList onDataChange: count=" + snapshot.getChildrenCount());
                    List<History> list = new ArrayList<>();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        History h = child.getValue(History.class);
                        if (h != null) {
                            h.setId(child.getKey());
                            list.add(h);
                        }
                    }
                    Collections.reverse(list);
                    listener.onDataLoaded(list);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "getHistoryList cancelled: " + error.getCode() + " " + error.getMessage());
                    listener.onDataLoaded(new ArrayList<>());
                }
            });
    }

    public void clearAllHistory(ActionCallback callback) {
        Log.d(TAG, "clearAllHistory: userId=" + currentUserId);
        FirebaseDatabase.getInstance().getReference(Constants.DB_HISTORIES)
            .child(currentUserId).removeValue()
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "clearAllHistory: success");
                callback.onResult(true);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "clearAllHistory: failed — " + e.getMessage());
                callback.onResult(false);
            });
    }
}
