package duongvip.app.recipecookingapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import duongvip.app.recipecookingapp.R;
import duongvip.app.recipecookingapp.databinding.ItemRecipeBinding;
import duongvip.app.recipecookingapp.interfaces.OnItemClickListener;
import duongvip.app.recipecookingapp.model.Recipe;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {
    private List<Recipe> recipeList;
    private final OnItemClickListener<Recipe> listener;

    public RecipeAdapter(List<Recipe> recipeList, OnItemClickListener<Recipe> listener) {
        this.recipeList = recipeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecipeBinding binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new RecipeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);
        ItemRecipeBinding b = holder.binding;

        b.tvRecipeName.setText(recipe.getName());
        b.tvCategory.setText(recipe.getCategoryName());
        b.tvCookingTime.setText(recipe.getCookingTime() + " phút");
        b.tvViewCount.setText(recipe.getViewCount() + " lượt xem");
        b.ratingBar.setRating((float) recipe.getRatingAvg());

        Glide.with(holder.itemView.getContext())
            .load(recipe.getThumbnailUrl())
            .centerCrop()
            .placeholder(R.drawable.placeholder_food)
            .into(b.ivThumbnail);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(recipe));
    }

    @Override
    public int getItemCount() { return recipeList.size(); }

    public void updateData(List<Recipe> newList) {
        this.recipeList = newList;
        notifyDataSetChanged();
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        final ItemRecipeBinding binding;
        RecipeViewHolder(ItemRecipeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
