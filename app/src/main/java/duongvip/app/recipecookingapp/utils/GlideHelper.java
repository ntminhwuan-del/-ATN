package duongvip.app.recipecookingapp.utils;

import android.content.Context;
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import duongvip.app.recipecookingapp.R;

public class GlideHelper {
    public static void loadImage(Context context, String url, ImageView imageView) {
        Glide.with(context)
            .load(url)
            .centerCrop()
            .placeholder(R.drawable.placeholder_food)
            .error(R.drawable.placeholder_food)
            .into(imageView);
    }

    public static void loadCircleImage(Context context, String url, ImageView imageView) {
        Glide.with(context)
            .load(url)
            .circleCrop()
            .placeholder(R.drawable.ic_default_avatar)
            .error(R.drawable.ic_default_avatar)
            .into(imageView);
    }

    public static void loadCategoryImage(Context context, String url, ImageView imageView) {
        Glide.with(context)
            .load(url)
            .centerCrop()
            .placeholder(R.drawable.placeholder_category)
            .error(R.drawable.placeholder_category)
            .into(imageView);
    }
}
