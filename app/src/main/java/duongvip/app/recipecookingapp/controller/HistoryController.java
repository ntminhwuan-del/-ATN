package duongvip.app.recipecookingapp.controller;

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
    private final String currentUserId;

    public interface ActionCallback {
        void onResult(boolean success);
    }

    public HistoryController() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
    }

    public void saveHistory(String recipeId) {
        if (currentUserId.isEmpty()) return;

        FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES).child(recipeId)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!snapshot.exists()) return;
                    Recipe recipe = snapshot.getValue(Recipe.class);
                    if (recipe == null) return;

                    Map<String, Object> data = new HashMap<>();
                    data.put("userId", currentUserId);
                    data.put("recipeId", recipeId);
                    data.put("recipeName", recipe.getName());
                    data.put("thumbnailUrl", recipe.getThumbnailUrl());
                    data.put("categoryName", recipe.getCategoryName());
                    data.put("viewedAt", ServerValue.TIMESTAMP);

                    // Use recipeId as key to avoid duplicates per user
                    FirebaseDatabase.getInstance().getReference(Constants.DB_HISTORIES)
                        .child(currentUserId).child(recipeId).setValue(data);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            });
    }

    public void getHistoryList(OnDataLoadListener<List<History>> listener) {
        FirebaseDatabase.getInstance().getReference(Constants.DB_HISTORIES)
            .child(currentUserId).orderByChild("viewedAt")
            .limitToLast(Constants.HISTORY_LIMIT)
            .addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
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
                    listener.onDataLoaded(new ArrayList<>());
                }
            });
    }

    public void clearAllHistory(ActionCallback callback) {
        FirebaseDatabase.getInstance().getReference(Constants.DB_HISTORIES)
            .child(currentUserId).removeValue()
            .addOnSuccessListener(unused -> callback.onResult(true))
            .addOnFailureListener(e -> callback.onResult(false));
    }
}
