package com.android.recipecookingapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import com.android.recipecookingapp.R;
import com.android.recipecookingapp.model.User;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.ViewHolder> {

    public interface OnActionListener {
        void onEdit(User user);
        void onDelete(User user);
    }

    private final List<User> userList;
    private final List<User> filteredList;
    private final OnActionListener listener;

    public AdminUserAdapter(List<User> userList, OnActionListener listener) {
        this.userList = userList;
        this.filteredList = new ArrayList<>(userList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_admin_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = filteredList.get(position);
        holder.tvName.setText(user.getDisplayName() != null ? user.getDisplayName() : "Không tên");
        holder.tvEmail.setText(user.getEmail() != null ? user.getEmail() : "");
        holder.tvRole.setText("admin".equals(user.getRole()) ? "Admin" : "User");
        holder.tvRole.setTextColor(holder.itemView.getContext().getResources().getColor(
            "admin".equals(user.getRole()) ? R.color.colorPrimary : android.R.color.darker_gray
        ));

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(user));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(user));
    }

    @Override
    public int getItemCount() { return filteredList.size(); }

    public void updateData(List<User> newList) {
        userList.clear();
        userList.addAll(newList);
        filter("");
    }

    public void filter(String query) {
        filteredList.clear();
        if (query == null || query.trim().isEmpty()) {
            filteredList.addAll(userList);
        } else {
            String q = query.trim().toLowerCase();
            for (User u : userList) {
                String name = u.getDisplayName() != null ? u.getDisplayName().toLowerCase() : "";
                String email = u.getEmail() != null ? u.getEmail().toLowerCase() : "";
                if (name.contains(q) || email.contains(q)) {
                    filteredList.add(u);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvRole;
        Button btnEdit, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserName);
            tvEmail = itemView.findViewById(R.id.tvUserEmail);
            tvRole = itemView.findViewById(R.id.tvUserRole);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
