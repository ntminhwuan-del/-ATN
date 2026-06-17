package com.android.recipecookingapp.view.fragment.admin;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.ArrayList;
import java.util.List;
import com.android.recipecookingapp.adapter.RatingAdapter;
import com.android.recipecookingapp.controller.RatingAdminController;
import com.android.recipecookingapp.databinding.FragmentRatingListBinding;
import com.android.recipecookingapp.model.Rating;

public class RatingListFragment extends Fragment {
    private static final String TAG = "CookGuide_RatingList";
    private FragmentRatingListBinding binding;
    private RatingAdminController controller;
    private RatingAdapter adapter;
    private final List<Rating> ratingList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRatingListBinding.inflate(inflater, container, false);
        controller = new RatingAdminController();

        setupRecyclerView();
        loadRatings();

        return binding.getRoot();
    }

    private void setupRecyclerView() {
        adapter = new RatingAdapter(ratingList);
        binding.rvRatings.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRatings.setAdapter(adapter);
    }

    private void loadRatings() {
        controller.getAllRatings(list -> {
            if (binding == null) return;
            Log.d(TAG, "loadRatings: count=" + list.size());
            adapter.updateData(list);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        controller.removeListeners();
        binding = null;
    }
}
