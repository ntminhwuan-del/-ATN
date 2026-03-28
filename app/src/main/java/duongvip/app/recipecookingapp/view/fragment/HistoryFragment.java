package duongvip.app.recipecookingapp.view.fragment;

import android.content.Intent;
import android.os.Bundle;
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
import duongvip.app.recipecookingapp.R;
import duongvip.app.recipecookingapp.adapter.HistoryAdapter;
import duongvip.app.recipecookingapp.controller.HistoryController;
import duongvip.app.recipecookingapp.databinding.FragmentHistoryBinding;
import duongvip.app.recipecookingapp.model.History;
import duongvip.app.recipecookingapp.utils.Constants;
import duongvip.app.recipecookingapp.view.activity.RecipeDetailActivity;

public class HistoryFragment extends Fragment {
    private FragmentHistoryBinding binding;
    private HistoryAdapter adapter;
    private final List<History> historyList = new ArrayList<>();
    private HistoryController historyController;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoryBinding.inflate(inflater, container, false);
        historyController = new HistoryController();

        adapter = new HistoryAdapter(historyList, history -> {
            Intent intent = new Intent(requireActivity(), RecipeDetailActivity.class);
            intent.putExtra(Constants.KEY_RECIPE_ID, history.getRecipeId());
            startActivity(intent);
        });

        binding.rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHistory.setAdapter(adapter);

        historyController.getHistoryList(list -> {
            if (binding == null) return;
            historyList.clear();
            historyList.addAll(list);
            adapter.notifyDataSetChanged();
            binding.tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        binding.btnClearHistory.setOnClickListener(v -> showClearHistoryDialog());

        return binding.getRoot();
    }

    private void showClearHistoryDialog() {
        new AlertDialog.Builder(requireContext())
            .setTitle("Xóa lịch sử")
            .setMessage(R.string.confirm_clear_history)
            .setPositiveButton(R.string.confirm, (dialog, which) -> {
                historyController.clearAllHistory(success -> {
                    if (binding == null) return;
                    if (success) {
                        historyList.clear();
                        adapter.notifyDataSetChanged();
                        binding.tvEmpty.setVisibility(View.VISIBLE);
                        Toast.makeText(requireContext(), "Đã xóa lịch sử", Toast.LENGTH_SHORT).show();
                    }
                });
            })
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
