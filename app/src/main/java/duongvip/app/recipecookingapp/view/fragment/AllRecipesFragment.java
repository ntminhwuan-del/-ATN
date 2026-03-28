package duongvip.app.recipecookingapp.view.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;
import duongvip.app.recipecookingapp.adapter.RecipeAdapter;
import duongvip.app.recipecookingapp.databinding.FragmentAllRecipesBinding;
import duongvip.app.recipecookingapp.model.Recipe;
import duongvip.app.recipecookingapp.utils.Constants;
import duongvip.app.recipecookingapp.view.activity.RecipeDetailActivity;

public class AllRecipesFragment extends Fragment {
    private FragmentAllRecipesBinding binding;
    private RecipeAdapter recipeAdapter;
    private final List<Recipe> recipeList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAllRecipesBinding.inflate(inflater, container, false);

        recipeAdapter = new RecipeAdapter(recipeList, recipe -> {
            Intent intent = new Intent(requireActivity(), RecipeDetailActivity.class);
            intent.putExtra(Constants.KEY_RECIPE_ID, recipe.getId());
            startActivity(intent);
        });

        binding.rvAllRecipes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAllRecipes.setAdapter(recipeAdapter);

        FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES)
            .orderByChild("name")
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
                    binding.tvCount.setText("Tổng: " + recipeList.size() + " món ăn");
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            });

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
