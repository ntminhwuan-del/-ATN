package duongvip.app.recipecookingapp.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import duongvip.app.recipecookingapp.databinding.ItemStepBinding;
import duongvip.app.recipecookingapp.model.Step;

public class StepAdapter extends RecyclerView.Adapter<StepAdapter.StepViewHolder> {
    private List<Step> stepList;

    public StepAdapter(List<Step> stepList) {
        this.stepList = stepList;
    }

    @NonNull
    @Override
    public StepViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStepBinding binding = ItemStepBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new StepViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StepViewHolder holder, int position) {
        Step step = stepList.get(position);
        holder.binding.tvStepOrder.setText(String.valueOf(step.getOrder()));
        holder.binding.tvStepDescription.setText(step.getDescription());
    }

    @Override
    public int getItemCount() { return stepList != null ? stepList.size() : 0; }

    public void updateData(List<Step> newList) {
        this.stepList = newList;
        notifyDataSetChanged();
    }

    static class StepViewHolder extends RecyclerView.ViewHolder {
        final ItemStepBinding binding;
        StepViewHolder(ItemStepBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
