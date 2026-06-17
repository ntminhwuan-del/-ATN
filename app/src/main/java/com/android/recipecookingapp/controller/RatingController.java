package com.android.recipecookingapp.controller;

import android.util.Log;
import androidx.annotation.NonNull;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;
import java.util.HashMap;
import java.util.Map;
import com.android.recipecookingapp.interfaces.OnDataLoadListener;
import com.android.recipecookingapp.model.Rating;
import com.android.recipecookingapp.utils.Constants;

public class RatingController {
    private static final String TAG = "CookGuide_Rating";
    private final String currentUserId;

    public interface RatingCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public RatingController() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
        Log.d(TAG, "RatingController init: userId=" + currentUserId);
    }

    public void submitRating(String recipeId, String recipeName, int star, String comment, RatingCallback callback) {
        if (currentUserId.isEmpty()) {
            Log.w(TAG, "submitRating: user not logged in");
            callback.onFailure("Chưa đăng nhập");
            return;
        }
        String ratingId = currentUserId + "_" + recipeId;
        Log.d(TAG, "submitRating: recipeId=" + recipeId + " recipeName=" + recipeName + " star=" + star + " ratingId=" + ratingId);

        // Read old rating first to determine update vs new, needed for incremental avg
        FirebaseDatabase.getInstance().getReference(Constants.DB_RATINGS).child(ratingId)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    boolean isUpdate = snapshot.exists();
                    long oldStar = 0;
                    if (isUpdate) {
                        Long old = snapshot.child("starCount").getValue(Long.class);
                        oldStar = old != null ? old : 0;
                    }
                    Log.d(TAG, "submitRating: isUpdate=" + isUpdate + " oldStar=" + oldStar);

                    Map<String, Object> ratingData = new HashMap<>();
                    ratingData.put("id", ratingId);
                    ratingData.put("userId", currentUserId);
                    ratingData.put("recipeId", recipeId);
                    ratingData.put("recipeName", recipeName);
                    ratingData.put("starCount", star);
                    ratingData.put("comment", comment);
                    ratingData.put("createdAt", ServerValue.TIMESTAMP);

                    final long finalOldStar = oldStar;
                    final boolean finalIsUpdate = isUpdate;

                    FirebaseDatabase.getInstance().getReference(Constants.DB_RATINGS).child(ratingId)
                        .setValue(ratingData)
                        .addOnSuccessListener(unused -> {
                            Log.d(TAG, "submitRating: rating saved, updating recipe avg...");
                            updateRecipeRatingAvg(recipeId, star, finalOldStar, finalIsUpdate, callback);
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "submitRating: save failed — " + e.getMessage());
                            callback.onFailure(e.getMessage());
                        });
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "submitRating: read old rating cancelled — " + error.getCode() + " " + error.getMessage());
                    callback.onFailure(error.getMessage());
                }
            });
    }

    // Uses a Transaction on the recipe node — no cross-collection query needed, no index required.
    // isUpdate=true: replace oldStar with newStar (count stays same)
    // isUpdate=false: new rating (count +1)
    private void updateRecipeRatingAvg(String recipeId, int newStar, long oldStar, boolean isUpdate, RatingCallback callback) {
        Log.d(TAG, "updateRecipeRatingAvg: recipeId=" + recipeId
            + " newStar=" + newStar + " oldStar=" + oldStar + " isUpdate=" + isUpdate);
        DatabaseReference recipeRef = FirebaseDatabase.getInstance()
            .getReference(Constants.DB_RECIPES).child(recipeId);

        recipeRef.runTransaction(new Transaction.Handler() {
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData mutableData) {
                Double currentAvg = mutableData.child("ratingAvg").getValue(Double.class);
                Long currentCount = mutableData.child("ratingCount").getValue(Long.class);
                if (currentAvg == null) currentAvg = 0.0;
                if (currentCount == null) currentCount = 0L;

                double newAvg;
                long newCount;
                if (isUpdate && currentCount > 0) {
                    newCount = currentCount;
                    newAvg = (currentAvg * currentCount - oldStar + newStar) / newCount;
                } else {
                    newCount = currentCount + 1;
                    newAvg = (currentAvg * currentCount + newStar) / newCount;
                }
                // Round to 1 decimal
                newAvg = Math.round(newAvg * 10.0) / 10.0;

                Log.d(TAG, "transaction: currentAvg=" + currentAvg + " currentCount=" + currentCount
                    + " → newAvg=" + newAvg + " newCount=" + newCount);

                mutableData.child("ratingAvg").setValue(newAvg);
                mutableData.child("ratingCount").setValue(newCount);
                return Transaction.success(mutableData);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot currentData) {
                if (error != null) {
                    Log.e(TAG, "updateRecipeRatingAvg transaction error: " + error.getCode() + " " + error.getMessage());
                    callback.onFailure(error.getMessage());
                } else {
                    Log.d(TAG, "updateRecipeRatingAvg transaction committed=" + committed);
                    callback.onSuccess();
                }
            }
        });
    }

    public void getUserRating(String recipeId, OnDataLoadListener<Rating> listener) {
        String ratingId = currentUserId + "_" + recipeId;
        Log.d(TAG, "getUserRating: ratingId=" + ratingId);
        FirebaseDatabase.getInstance().getReference(Constants.DB_RATINGS).child(ratingId)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Rating rating = snapshot.exists() ? snapshot.getValue(Rating.class) : null;
                    Log.d(TAG, "getUserRating: exists=" + snapshot.exists());
                    listener.onDataLoaded(rating);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "getUserRating cancelled: " + error.getCode() + " " + error.getMessage());
                    listener.onDataLoaded(null);
                }
            });
    }
}
