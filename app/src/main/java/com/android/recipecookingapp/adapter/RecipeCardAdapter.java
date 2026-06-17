package com.android.recipecookingapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import com.android.recipecookingapp.R;
import com.android.recipecookingapp.databinding.ItemRecipeCardBinding;
import com.android.recipecookingapp.interfaces.OnItemClickListener;
import com.android.recipecookingapp.model.Recipe;

public class RecipeCardAdapter extends RecyclerView.Adapter<RecipeCardAdapter.ViewHolder> {
    private List<Recipe> list;
    private final OnItemClickListener<Recipe> listener;

    public RecipeCardAdapter(List<Recipe> list, OnItemClickListener<Recipe> listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecipeCardBinding binding = ItemRecipeCardBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Recipe recipe = list.get(position);
        holder.binding.tvRecipeName.setText(recipe.getName());
        holder.binding.tvCookingTime.setText(recipe.getCookingTime() + " phút");
        Glide.with(holder.itemView.getContext())
            .load(recipe.getThumbnailUrl())
            .centerCrop()
            .placeholder(R.drawable.placeholder_food)
            .into(holder.binding.ivThumbnail);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(recipe));
    }

    @Override
    public int getItemCount() { return list.size(); }

    public void updateData(List<Recipe> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemRecipeCardBinding binding;
        ViewHolder(ItemRecipeCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
