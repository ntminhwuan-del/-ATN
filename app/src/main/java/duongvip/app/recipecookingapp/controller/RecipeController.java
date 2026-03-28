package duongvip.app.recipecookingapp.controller;

import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;
import duongvip.app.recipecookingapp.model.Recipe;
import duongvip.app.recipecookingapp.utils.Constants;

public class RecipeController {

    public interface RecipeCallback {
        void onResult(Recipe recipe);
    }

    public RecipeController() {}

    public void getRecipeById(String recipeId, RecipeCallback callback) {
        FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES).child(recipeId)
            .addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Recipe recipe = snapshot.getValue(Recipe.class);
                    if (recipe != null) recipe.setId(snapshot.getKey());
                    callback.onResult(recipe);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    callback.onResult(null);
                }
            });
    }

    public void incrementViewCount(String recipeId) {
        DatabaseReference viewCountRef = FirebaseDatabase.getInstance()
            .getReference(Constants.DB_RECIPES).child(recipeId).child("viewCount");
        viewCountRef.runTransaction(new Transaction.Handler() {
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Long count = currentData.getValue(Long.class);
                currentData.setValue(count == null ? 1 : count + 1);
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot currentData) {}
        });
    }
}
