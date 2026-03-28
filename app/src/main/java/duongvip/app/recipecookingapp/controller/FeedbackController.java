package duongvip.app.recipecookingapp.controller;

import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import java.util.HashMap;
import java.util.Map;
import duongvip.app.recipecookingapp.utils.Constants;

public class FeedbackController {
    private static final String TAG = "CookGuide_Feedback";
    private final FirebaseAuth auth;

    public interface FeedbackCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public FeedbackController() {
        auth = FirebaseAuth.getInstance();
        Log.d(TAG, "FeedbackController init");
    }

    public void sendFeedback(String type, String content, int starRating, FeedbackCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Log.w(TAG, "sendFeedback: user not logged in");
            callback.onFailure("Chưa đăng nhập");
            return;
        }
        Log.d(TAG, "sendFeedback: userId=" + user.getUid() + " type=" + type + " star=" + starRating);

        DatabaseReference feedbackRef = FirebaseDatabase.getInstance()
            .getReference(Constants.DB_FEEDBACKS).push();

        Map<String, Object> feedbackData = new HashMap<>();
        feedbackData.put("id", feedbackRef.getKey());
        feedbackData.put("userId", user.getUid());
        feedbackData.put("userEmail", user.getEmail());
        feedbackData.put("userName", user.getDisplayName() != null ? user.getDisplayName() : "");
        feedbackData.put("type", type);
        feedbackData.put("content", content);
        feedbackData.put("starRating", starRating);
        feedbackData.put("sentAt", ServerValue.TIMESTAMP);

        feedbackRef.setValue(feedbackData)
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "sendFeedback: success id=" + feedbackRef.getKey());
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "sendFeedback: failed — " + e.getMessage());
                callback.onFailure(e.getMessage());
            });
    }
}
