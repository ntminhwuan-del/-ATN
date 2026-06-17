package com.android.recipecookingapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import com.android.recipecookingapp.R;
import com.android.recipecookingapp.databinding.ItemHistoryBinding;
import com.android.recipecookingapp.interfaces.OnItemClickListener;
import com.android.recipecookingapp.model.History;
import com.android.recipecookingapp.utils.DateTimeUtils;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {
    private final List<History> historyList;
    private final OnItemClickListener<History> listener;

    public HistoryAdapter(List<History> historyList, OnItemClickListener<History> listener) {
        this.historyList = historyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHistoryBinding binding = ItemHistoryBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new HistoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        History history = historyList.get(position);
        holder.binding.tvRecipeName.setText(history.getRecipeName());
        holder.binding.tvCategoryName.setText(history.getCategoryName());
        holder.binding.tvViewedAt.setText("Xem lúc: " + DateTimeUtils.formatDateTime(history.getViewedAt()));

        Glide.with(holder.itemView.getContext())
            .load(history.getThumbnailUrl())
            .centerCrop()
            .placeholder(R.drawable.placeholder_food)
            .into(holder.binding.ivThumbnail);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(history));
    }

    @Override
    public int getItemCount() { return historyList.size(); }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        final ItemHistoryBinding binding;
        HistoryViewHolder(ItemHistoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
