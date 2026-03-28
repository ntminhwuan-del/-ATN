package duongvip.app.recipecookingapp.controller;

import androidx.annotation.NonNull;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import java.util.HashMap;
import java.util.Map;
import duongvip.app.recipecookingapp.interfaces.OnDataLoadListener;
import duongvip.app.recipecookingapp.model.Rating;
import duongvip.app.recipecookingapp.utils.Constants;

public class RatingController {
    private final String currentUserId;

    public interface RatingCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public RatingController() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
    }

    public void submitRating(String recipeId, int star, String comment, RatingCallback callback) {
        String ratingId = currentUserId + "_" + recipeId;

        Map<String, Object> ratingData = new HashMap<>();
        ratingData.put("id", ratingId);
        ratingData.put("userId", currentUserId);
        ratingData.put("recipeId", recipeId);
        ratingData.put("starCount", star);
        ratingData.put("comment", comment);
        ratingData.put("createdAt", ServerValue.TIMESTAMP);

        FirebaseDatabase.getInstance().getReference(Constants.DB_RATINGS).child(ratingId)
            .setValue(ratingData)
            .addOnSuccessListener(unused -> updateRecipeRatingAvg(recipeId, callback))
            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    private void updateRecipeRatingAvg(String recipeId, RatingCallback callback) {
        FirebaseDatabase.getInstance().getReference(Constants.DB_RATINGS)
            .orderByChild("recipeId").equalTo(recipeId)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    long total = 0;
                    long count = snapshot.getChildrenCount();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        Long star = child.child("starCount").getValue(Long.class);
                        if (star != null) total += star;
                    }
                    double avg = count > 0 ? (double) total / count : 0;

                    Map<String, Object> updates = new HashMap<>();
                    updates.put("ratingAvg", avg);
                    updates.put("ratingCount", count);

                    FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES).child(recipeId)
                        .updateChildren(updates)
                        .addOnSuccessListener(unused -> callback.onSuccess())
                        .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    callback.onFailure(error.getMessage());
                }
            });
    }

    public void getUserRating(String recipeId, OnDataLoadListener<Rating> listener) {
        String ratingId = currentUserId + "_" + recipeId;
        FirebaseDatabase.getInstance().getReference(Constants.DB_RATINGS).child(ratingId)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Rating rating = snapshot.exists() ? snapshot.getValue(Rating.class) : null;
                    listener.onDataLoaded(rating);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    listener.onDataLoaded(null);
                }
            });
    }
}
