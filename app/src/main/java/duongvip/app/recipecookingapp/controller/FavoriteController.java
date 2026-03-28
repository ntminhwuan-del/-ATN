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
import duongvip.app.recipecookingapp.model.Favorite;
import duongvip.app.recipecookingapp.model.Recipe;
import duongvip.app.recipecookingapp.utils.Constants;

public class FavoriteController {
    private final String currentUserId;

    public interface ActionCallback {
        void onResult(boolean success);
    }

    public FavoriteController() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        currentUserId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
    }

    public void addFavorite(Recipe recipe, ActionCallback callback) {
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
            .addOnSuccessListener(unused -> callback.onResult(true))
            .addOnFailureListener(e -> callback.onResult(false));
    }

    public void removeFavorite(String recipeId, ActionCallback callback) {
        FirebaseDatabase.getInstance().getReference(Constants.DB_FAVORITES)
            .child(currentUserId).child(recipeId).removeValue()
            .addOnSuccessListener(unused -> callback.onResult(true))
            .addOnFailureListener(e -> callback.onResult(false));
    }

    public void isFavorite(String recipeId, ActionCallback callback) {
        FirebaseDatabase.getInstance().getReference(Constants.DB_FAVORITES)
            .child(currentUserId).child(recipeId)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    callback.onResult(snapshot.exists());
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    callback.onResult(false);
                }
            });
    }

    public void getFavoriteList(OnDataLoadListener<List<Favorite>> listener) {
        FirebaseDatabase.getInstance().getReference(Constants.DB_FAVORITES)
            .child(currentUserId).orderByChild("addedAt")
            .addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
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
                    listener.onDataLoaded(new ArrayList<>());
                }
            });
    }
}
