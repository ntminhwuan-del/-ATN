package duongvip.app.recipecookingapp.view.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;
import duongvip.app.recipecookingapp.adapter.RecipeAdapter;
import duongvip.app.recipecookingapp.databinding.ActivityCategoryDetailBinding;
import duongvip.app.recipecookingapp.model.Recipe;
import duongvip.app.recipecookingapp.utils.Constants;

public class CategoryDetailActivity extends AppCompatActivity {
    private ActivityCategoryDetailBinding binding;
    private RecipeAdapter recipeAdapter;
    private final List<Recipe> recipeList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoryDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String categoryId = getIntent().getStringExtra(Constants.KEY_CATEGORY_ID);
        String categoryName = getIntent().getStringExtra(Constants.KEY_CATEGORY_NAME);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(categoryName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recipeAdapter = new RecipeAdapter(recipeList, recipe -> {
            Intent intent = new Intent(this, RecipeDetailActivity.class);
            intent.putExtra(Constants.KEY_RECIPE_ID, recipe.getId());
            startActivity(intent);
        });

        binding.rvRecipes.setLayoutManager(new LinearLayoutManager(this));
        binding.rvRecipes.setAdapter(recipeAdapter);

        if (categoryId != null) {
            FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES)
                .orderByChild("categoryId").equalTo(categoryId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (binding == null) return;
                        recipeList.clear();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            Recipe r = child.getValue(Recipe.class);
                            if (r != null) {
                                r.setId(child.getKey());
                                recipeList.add(r);
                            }
                        }
                        recipeAdapter.notifyDataSetChanged();
                        binding.tvEmpty.setVisibility(recipeList.isEmpty() ? View.VISIBLE : View.GONE);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
