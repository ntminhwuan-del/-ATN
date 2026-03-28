package duongvip.app.recipecookingapp.view.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;
import duongvip.app.recipecookingapp.adapter.RecipeAdapter;
import duongvip.app.recipecookingapp.databinding.FragmentSearchBinding;
import duongvip.app.recipecookingapp.model.Recipe;
import duongvip.app.recipecookingapp.utils.Constants;
import duongvip.app.recipecookingapp.view.activity.RecipeDetailActivity;

public class SearchFragment extends Fragment {
    private FragmentSearchBinding binding;
    private RecipeAdapter searchAdapter;
    private final List<Recipe> searchResults = new ArrayList<>();
    private DatabaseReference searchRef;
    private ValueEventListener searchListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        setupRecyclerView();
        setupSearchInput();
        return binding.getRoot();
    }

    private void setupRecyclerView() {
        searchAdapter = new RecipeAdapter(searchResults, recipe -> {
            Intent intent = new Intent(requireActivity(), RecipeDetailActivity.class);
            intent.putExtra(Constants.KEY_RECIPE_ID, recipe.getId());
            startActivity(intent);
        });
        binding.rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSearchResults.setAdapter(searchAdapter);
    }

    private void setupSearchInput() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}

            @Override
            public void afterTextChanged(Editable s) {
                String keyword = s.toString().trim().toLowerCase();
                if (keyword.isEmpty()) {
                    removeSearchListener();
                    searchResults.clear();
                    searchAdapter.notifyDataSetChanged();
                    if (binding != null) binding.tvEmpty.setVisibility(View.VISIBLE);
                } else {
                    searchRecipes(keyword);
                }
            }
        });
    }

    private void searchRecipes(String keyword) {
        removeSearchListener();

        searchRef = FirebaseDatabase.getInstance().getReference(Constants.DB_RECIPES)
            .orderByChild("nameLower").startAt(keyword).endAt(keyword + "\uf8ff");

        searchListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (binding == null) return;
                searchResults.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Recipe recipe = child.getValue(Recipe.class);
                    if (recipe != null) {
                        recipe.setId(child.getKey());
                        searchResults.add(recipe);
                    }
                }
                searchAdapter.notifyDataSetChanged();
                binding.tvEmpty.setVisibility(searchResults.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };

        searchRef.addValueEventListener(searchListener);
    }

    private void removeSearchListener() {
        if (searchRef != null && searchListener != null) {
            searchRef.removeEventListener(searchListener);
            searchListener = null;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        removeSearchListener();
        binding = null;
    }
}
