package com.android.recipecookingapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import com.android.recipecookingapp.R;
import com.android.recipecookingapp.model.Rating;

public class RatingAdapter extends RecyclerView.Adapter<RatingAdapter.ViewHolder> {

    private final List<Rating> ratingList;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public RatingAdapter(List<Rating> ratingList) {
        this.ratingList = ratingList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_rating_admin, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Rating rating = ratingList.get(position);
        holder.tvRecipeName.setText(rating.getRecipeName() != null ? rating.getRecipeName() : "");
        holder.tvUserId.setText("User: " + (rating.getUserId() != null
            ? rating.getUserId().substring(0, Math.min(8, rating.getUserId().length())) + "..."
            : ""));
        holder.ratingBar.setRating(rating.getStarCount());
        holder.tvComment.setText(rating.getComment() != null && !rating.getComment().isEmpty()
            ? rating.getComment() : "(Không có nhận xét)");
        holder.tvDate.setText(dateFormat.format(new Date(rating.getCreatedAt())));
    }

    @Override
    public int getItemCount() { return ratingList.size(); }

    public void updateData(List<Rating> newList) {
        ratingList.clear();
        ratingList.addAll(newList);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRecipeName, tvUserId, tvComment, tvDate;
        RatingBar ratingBar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRecipeName = itemView.findViewById(R.id.tvRecipeName);
            tvUserId = itemView.findViewById(R.id.tvUserId);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            tvComment = itemView.findViewById(R.id.tvComment);
            tvDate = itemView.findViewById(R.id.tvDate);
        }
    }
}
