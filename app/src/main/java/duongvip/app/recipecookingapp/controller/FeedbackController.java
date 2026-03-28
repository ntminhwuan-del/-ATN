package duongvip.app.recipecookingapp.controller;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import java.util.HashMap;
import java.util.Map;
import duongvip.app.recipecookingapp.utils.Constants;

public class FeedbackController {
    private final FirebaseAuth auth;

    public interface FeedbackCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public FeedbackController() {
        auth = FirebaseAuth.getInstance();
    }

    public void sendFeedback(String type, String content, int starRating, FeedbackCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onFailure("Chưa đăng nhập");
            return;
        }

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
            .addOnSuccessListener(unused -> callback.onSuccess())
            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }
}
