package com.android.recipecookingapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import com.android.recipecookingapp.R;
import com.android.recipecookingapp.model.Feedback;

public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.ViewHolder> {

    public interface OnDeleteListener {
        void onDelete(Feedback feedback);
    }

    private final List<Feedback> feedbackList;
    private final OnDeleteListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public FeedbackAdapter(List<Feedback> feedbackList, OnDeleteListener listener) {
        this.feedbackList = feedbackList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_feedback, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Feedback fb = feedbackList.get(position);
        holder.tvUserName.setText(fb.getUserName() != null ? fb.getUserName() : "Ẩn danh");
        holder.tvUserEmail.setText(fb.getUserEmail() != null ? fb.getUserEmail() : "");
        holder.tvType.setText(fb.getType() != null ? fb.getType() : "");
        holder.tvContent.setText(fb.getContent() != null ? fb.getContent() : "");
        holder.ratingBar.setRating(fb.getStarRating());
        holder.tvDate.setText(dateFormat.format(new Date(fb.getSentAt())));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(fb));
    }

    @Override
    public int getItemCount() { return feedbackList.size(); }

    public void updateData(List<Feedback> newList) {
        feedbackList.clear();
        feedbackList.addAll(newList);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvUserEmail, tvType, tvContent, tvDate;
        RatingBar ratingBar;
        Button btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvType = itemView.findViewById(R.id.tvFeedbackType);
            tvContent = itemView.findViewById(R.id.tvFeedbackContent);
            tvDate = itemView.findViewById(R.id.tvFeedbackDate);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
