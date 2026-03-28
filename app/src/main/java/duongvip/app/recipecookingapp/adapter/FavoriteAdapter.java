package duongvip.app.recipecookingapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import duongvip.app.recipecookingapp.R;
import duongvip.app.recipecookingapp.databinding.ItemFavoriteBinding;
import duongvip.app.recipecookingapp.interfaces.OnItemClickListener;
import duongvip.app.recipecookingapp.model.Favorite;
import duongvip.app.recipecookingapp.utils.DateTimeUtils;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder> {
    private final List<Favorite> favoriteList;
    private final OnItemClickListener<Favorite> listener;

    public FavoriteAdapter(List<Favorite> favoriteList, OnItemClickListener<Favorite> listener) {
        this.favoriteList = favoriteList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFavoriteBinding binding = ItemFavoriteBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new FavoriteViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        Favorite favorite = favoriteList.get(position);
        holder.binding.tvRecipeName.setText(favorite.getRecipeName());
        holder.binding.tvCategoryName.setText(favorite.getCategoryName());
        holder.binding.tvAddedAt.setText("Đã thêm: " + DateTimeUtils.formatDate(favorite.getAddedAt()));

        Glide.with(holder.itemView.getContext())
            .load(favorite.getThumbnailUrl())
            .centerCrop()
            .placeholder(R.drawable.placeholder_food)
            .into(holder.binding.ivThumbnail);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(favorite));
    }

    @Override
    public int getItemCount() { return favoriteList.size(); }

    static class FavoriteViewHolder extends RecyclerView.ViewHolder {
        final ItemFavoriteBinding binding;
        FavoriteViewHolder(ItemFavoriteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
