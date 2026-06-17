package com.android.recipecookingapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import com.android.recipecookingapp.R;
import com.android.recipecookingapp.databinding.ItemBannerBinding;
import com.android.recipecookingapp.interfaces.OnItemClickListener;
import com.android.recipecookingapp.model.Recipe;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerViewHolder> {
    private final List<Recipe> bannerList;
    private final OnItemClickListener<Recipe> listener;

    public BannerAdapter(List<Recipe> bannerList, OnItemClickListener<Recipe> listener) {
        this.bannerList = bannerList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BannerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBannerBinding binding = ItemBannerBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new BannerViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerViewHolder holder, int position) {
        Recipe recipe = bannerList.get(position);
        holder.binding.tvBannerTitle.setText(recipe.getName());
        Glide.with(holder.itemView.getContext())
            .load(recipe.getThumbnailUrl())
            .centerCrop()
            .placeholder(R.drawable.placeholder_food)
            .into(holder.binding.ivBanner);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(recipe));
    }

    @Override
    public int getItemCount() { return bannerList.size(); }

    static class BannerViewHolder extends RecyclerView.ViewHolder {
        final ItemBannerBinding binding;
        BannerViewHolder(ItemBannerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
