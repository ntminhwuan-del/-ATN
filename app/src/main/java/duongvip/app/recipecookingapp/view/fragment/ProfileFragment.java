package duongvip.app.recipecookingapp.view.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import duongvip.app.recipecookingapp.R;
import duongvip.app.recipecookingapp.databinding.FragmentProfileBinding;
import duongvip.app.recipecookingapp.view.activity.ChangePasswordActivity;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        loadUserProfile();
        binding.btnChangePassword.setOnClickListener(v ->
            startActivity(new Intent(requireActivity(), ChangePasswordActivity.class)));
        return binding.getRoot();
    }

    private void loadUserProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        binding.tvEmail.setText(user.getEmail());
        binding.tvName.setText(user.getDisplayName() != null ? user.getDisplayName() : "Người dùng");

        if (user.getPhotoUrl() != null) {
            Glide.with(requireContext())
                .load(user.getPhotoUrl())
                .placeholder(R.drawable.ic_default_avatar)
                .circleCrop()
                .into(binding.ivAvatar);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
