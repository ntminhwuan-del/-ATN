package duongvip.app.recipecookingapp.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import duongvip.app.recipecookingapp.controller.FeedbackController;
import duongvip.app.recipecookingapp.databinding.FragmentFeedbackBinding;

public class FeedbackFragment extends Fragment {
    private FragmentFeedbackBinding binding;
    private FeedbackController feedbackController;
    private final String[] feedbackTypes = {"Góp ý", "Báo lỗi", "Khen ngợi", "Khác"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFeedbackBinding.inflate(inflater, container, false);
        feedbackController = new FeedbackController();
        setupSpinner();
        binding.btnSendFeedback.setOnClickListener(v -> sendFeedback());
        return binding.getRoot();
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            requireContext(), android.R.layout.simple_spinner_item, feedbackTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerFeedbackType.setAdapter(adapter);
    }

    private void sendFeedback() {
        String type = feedbackTypes[binding.spinnerFeedbackType.getSelectedItemPosition()];
        String content = binding.etFeedbackContent.getText().toString().trim();
        int starRating = (int) binding.ratingBarApp.getRating();

        if (content.isEmpty()) {
            binding.etFeedbackContent.setError("Vui lòng nhập nội dung phản hồi");
            return;
        }
        if (starRating == 0) {
            Toast.makeText(requireContext(), "Vui lòng đánh giá ứng dụng", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnSendFeedback.setEnabled(false);

        feedbackController.sendFeedback(type, content, starRating, new FeedbackController.FeedbackCallback() {
            @Override
            public void onSuccess() {
                if (binding == null) return;
                binding.btnSendFeedback.setEnabled(true);
                binding.etFeedbackContent.setText("");
                binding.ratingBarApp.setRating(0);
                Toast.makeText(requireContext(), "Cảm ơn bạn đã gửi phản hồi!", Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(String error) {
                if (binding == null) return;
                binding.btnSendFeedback.setEnabled(true);
                Toast.makeText(requireContext(), "Gửi thất bại: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
