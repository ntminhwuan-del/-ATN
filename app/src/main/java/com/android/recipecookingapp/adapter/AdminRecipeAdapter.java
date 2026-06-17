package com.android.recipecookingapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import com.android.recipecookingapp.R;
import com.android.recipecookingapp.model.Recipe;

public class AdminRecipeAdapter extends RecyclerView.Adapter<AdminRecipeAdapter.ViewHolder> {

    public interface OnActionListener {
        void onEdit(Recipe recipe);
        void onDelete(Recipe recipe);
    }

    private final Context context;
    private final List<Recipe> recipeList;
    private final OnActionListener listener;

    public AdminRecipeAdapter(Context context, List<Recipe> recipeList, OnActionListener listener) {
        this.context = context;
        this.recipeList = recipeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_admin_recipe, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);
        holder.tvName.setText(recipe.getName());
        holder.tvCategory.setText(recipe.getCategoryName());
        holder.tvStats.setText("⏱ " + recipe.getCookingTime() + " phút  ★ " + recipe.getRatingAvg()
            + "  👁 " + recipe.getViewCount());
        holder.tvFeatured.setVisibility(recipe.isFeatured() ? View.VISIBLE : View.GONE);
        Glide.with(context)
            .load(recipe.getThumbnailUrl())
            .centerCrop()
            .placeholder(R.drawable.placeholder_food)
            .into(holder.ivThumbnail);
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(recipe));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(recipe));
    }

    @Override
    public int getItemCount() { return recipeList.size(); }

    public void updateData(List<Recipe> newList) {
        recipeList.clear();
        recipeList.addAll(newList);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail;
        TextView tvName, tvCategory, tvStats, tvFeatured;
        Button btnEdit, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvName = itemView.findViewById(R.id.tvRecipeName);
            tvCategory = itemView.findViewById(R.id.tvRecipeCategory);
            tvStats = itemView.findViewById(R.id.tvRecipeStats);
            tvFeatured = itemView.findViewById(R.id.tvFeatured);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
