package com.android.recipecookingapp.view.fragment.admin;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.ArrayList;
import java.util.List;
import com.android.recipecookingapp.adapter.FeedbackAdapter;
import com.android.recipecookingapp.controller.FeedbackAdminController;
import com.android.recipecookingapp.databinding.FragmentFeedbackListBinding;
import com.android.recipecookingapp.model.Feedback;

public class FeedbackListFragment extends Fragment {
    private static final String TAG = "CookGuide_FeedbackList";
    private FragmentFeedbackListBinding binding;
    private FeedbackAdminController controller;
    private FeedbackAdapter adapter;
    private final List<Feedback> feedbackList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFeedbackListBinding.inflate(inflater, container, false);
        controller = new FeedbackAdminController();

        setupRecyclerView();
        loadFeedbacks();

        return binding.getRoot();
    }

    private void setupRecyclerView() {
        adapter = new FeedbackAdapter(feedbackList, feedback -> showDeleteDialog(feedback));
        binding.rvFeedbacks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvFeedbacks.setAdapter(adapter);
    }

    private void loadFeedbacks() {
        controller.getAllFeedbacks(list -> {
            if (binding == null) return;
            Log.d(TAG, "loadFeedbacks: count=" + list.size());
            adapter.updateData(list);
        });
    }

    private void showDeleteDialog(Feedback feedback) {
        new AlertDialog.Builder(requireContext())
            .setTitle("Xoá phản hồi")
            .setMessage("Xoá phản hồi từ " + feedback.getUserName() + "?")
            .setPositiveButton("Xoá", (dialog, which) -> {
                controller.deleteFeedback(feedback.getId(), new FeedbackAdminController.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        Log.d(TAG, "deleteFeedback success: " + feedback.getId());
                        Toast.makeText(requireContext(), "Đã xoá phản hồi", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onFailure(String error) {
                        Log.e(TAG, "deleteFeedback failed: " + error);
                        Toast.makeText(requireContext(), "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            })
            .setNegativeButton("Huỷ", null)
            .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        controller.removeListeners();
        binding = null;
    }
}
