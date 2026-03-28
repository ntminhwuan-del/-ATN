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
import java.util.ArrayList;
import java.util.List;
import duongvip.app.recipecookingapp.adapter.FavoriteAdapter;
import duongvip.app.recipecookingapp.controller.FavoriteController;
import duongvip.app.recipecookingapp.databinding.FragmentFavoriteBinding;
import duongvip.app.recipecookingapp.model.Favorite;
import duongvip.app.recipecookingapp.utils.Constants;
import duongvip.app.recipecookingapp.view.activity.RecipeDetailActivity;

public class FavoriteFragment extends Fragment {
    private FragmentFavoriteBinding binding;
    private FavoriteAdapter adapter;
    private final List<Favorite> favoriteList = new ArrayList<>();
    private FavoriteController favoriteController;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoriteBinding.inflate(inflater, container, false);
        favoriteController = new FavoriteController();

        adapter = new FavoriteAdapter(favoriteList, favorite -> {
            Intent intent = new Intent(requireActivity(), RecipeDetailActivity.class);
            intent.putExtra(Constants.KEY_RECIPE_ID, favorite.getRecipeId());
            startActivity(intent);
        });

        binding.rvFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvFavorites.setAdapter(adapter);

        favoriteController.getFavoriteList(list -> {
            if (binding == null) return;
            favoriteList.clear();
            favoriteList.addAll(list);
            adapter.notifyDataSetChanged();
            binding.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
