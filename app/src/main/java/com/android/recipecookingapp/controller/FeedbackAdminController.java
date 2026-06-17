package com.android.recipecookingapp.controller;

import android.util.Log;
import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;
import com.android.recipecookingapp.interfaces.OnDataLoadListener;
import com.android.recipecookingapp.model.Feedback;
import com.android.recipecookingapp.utils.Constants;

public class FeedbackAdminController {
    private static final String TAG = "CookGuide_FbAdmin";
    private final DatabaseReference dbRef;
    private ValueEventListener feedbacksListener;

    public interface ActionCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public FeedbackAdminController() {
        dbRef = FirebaseDatabase.getInstance().getReference(Constants.DB_FEEDBACKS);
        Log.d(TAG, "FeedbackAdminController init");
    }

    public void removeListeners() {
        if (feedbacksListener != null) {
            dbRef.removeEventListener(feedbacksListener);
            feedbacksListener = null;
            Log.d(TAG, "removeListeners");
        }
    }

    public void getAllFeedbacks(OnDataLoadListener<List<Feedback>> listener) {
        Log.d(TAG, "getAllFeedbacks");
        feedbacksListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d(TAG, "getAllFeedbacks onDataChange: count=" + snapshot.getChildrenCount());
                List<Feedback> list = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Feedback fb = child.getValue(Feedback.class);
                    if (fb != null) {
                        fb.setId(child.getKey());
                        list.add(fb);
                    }
                }
                list.sort((a, b) -> Long.compare(b.getSentAt(), a.getSentAt()));
                listener.onDataLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "getAllFeedbacks cancelled: " + error.getCode() + " " + error.getMessage());
                listener.onDataLoaded(new ArrayList<>());
            }
        };
        dbRef.addValueEventListener(feedbacksListener);
    }

    public void deleteFeedback(String feedbackId, ActionCallback callback) {
        Log.d(TAG, "deleteFeedback: id=" + feedbackId);
        dbRef.child(feedbackId).removeValue()
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "deleteFeedback success: " + feedbackId);
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "deleteFeedback failed: " + e.getMessage());
                callback.onFailure(e.getMessage());
            });
    }
}
