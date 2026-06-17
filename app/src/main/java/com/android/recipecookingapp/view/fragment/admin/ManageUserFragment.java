package com.android.recipecookingapp.view.fragment.admin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.ArrayList;
import java.util.List;
import com.android.recipecookingapp.R;
import com.android.recipecookingapp.adapter.AdminUserAdapter;
import com.android.recipecookingapp.controller.UserAdminController;
import com.android.recipecookingapp.databinding.FragmentManageUserBinding;
import com.android.recipecookingapp.model.User;

public class ManageUserFragment extends Fragment {
    private static final String TAG = "CookGuide_ManageUser";
    private FragmentManageUserBinding binding;
    private UserAdminController controller;
    private AdminUserAdapter adapter;
    private final List<User> userList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentManageUserBinding.inflate(inflater, container, false);
        controller = new UserAdminController();

        setupRecyclerView();
        setupSearch();
        loadUsers();

        return binding.getRoot();
    }

    private void setupRecyclerView() {
        adapter = new AdminUserAdapter(userList, new AdminUserAdapter.OnActionListener() {
            @Override
            public void onEdit(User user) {
                showEditDialog(user);
            }

            @Override
            public void onDelete(User user) {
                showDeleteDialog(user);
            }
        });
        binding.rvUsers.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvUsers.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadUsers() {
        controller.getAllUsers(list -> {
            Log.d(TAG, "loadUsers: count=" + list.size());
            String currentQuery = binding != null ? binding.etSearch.getText().toString() : "";
            adapter.updateData(list);
            adapter.filter(currentQuery);
        });
    }

    private void showEditDialog(User user) {
        View dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_user, null);
        EditText etName = dialogView.findViewById(R.id.etDisplayName);
        Spinner spinnerRole = dialogView.findViewById(R.id.spinnerRole);

        etName.setText(user.getDisplayName() != null ? user.getDisplayName() : "");

        String[] roles = {"user", "admin"};
        String[] roleLabels = {"User", "Admin"};
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(requireContext(),
            android.R.layout.simple_spinner_item, roleLabels);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(roleAdapter);

        int currentRoleIndex = "admin".equals(user.getRole()) ? 1 : 0;
        spinnerRole.setSelection(currentRoleIndex);

        new AlertDialog.Builder(requireContext())
            .setTitle("Sửa tài khoản")
            .setView(dialogView)
            .setPositiveButton("Lưu", (dialog, which) -> {
                String newName = etName.getText().toString().trim();
                String newRole = roles[spinnerRole.getSelectedItemPosition()];
                if (newName.isEmpty()) {
                    Toast.makeText(requireContext(), "Tên không được trống", Toast.LENGTH_SHORT).show();
                    return;
                }
                controller.updateUser(user.getUid(), newName, newRole, new UserAdminController.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        Log.d(TAG, "updateUser success: uid=" + user.getUid());
                        Toast.makeText(requireContext(), "Đã cập nhật tài khoản", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onFailure(String error) {
                        Log.e(TAG, "updateUser failed: " + error);
                        Toast.makeText(requireContext(), "Lỗi: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            })
            .setNegativeButton("Huỷ", null)
            .show();
    }

    private void showDeleteDialog(User user) {
        String name = user.getDisplayName() != null ? user.getDisplayName() : user.getEmail();
        new AlertDialog.Builder(requireContext())
            .setTitle("Xoá tài khoản")
            .setMessage("Xoá tài khoản \"" + name + "\" khỏi hệ thống?\n(Chỉ xoá dữ liệu, không xoá Firebase Auth)")
            .setPositiveButton("Xoá", (dialog, which) -> {
                controller.deleteUser(user.getUid(), new UserAdminController.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        Log.d(TAG, "deleteUser success: uid=" + user.getUid());
                        Toast.makeText(requireContext(), "Đã xoá tài khoản", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onFailure(String error) {
                        Log.e(TAG, "deleteUser failed: " + error);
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
