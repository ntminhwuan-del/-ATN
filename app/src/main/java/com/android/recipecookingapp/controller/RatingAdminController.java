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
import com.android.recipecookingapp.model.Rating;
import com.android.recipecookingapp.utils.Constants;

public class RatingAdminController {
    private static final String TAG = "CookGuide_RatingAdmin";
    private final DatabaseReference dbRef;
    private ValueEventListener ratingsListener;

    public RatingAdminController() {
        dbRef = FirebaseDatabase.getInstance().getReference(Constants.DB_RATINGS);
        Log.d(TAG, "RatingAdminController init");
    }

    public void removeListeners() {
        if (ratingsListener != null) {
            dbRef.removeEventListener(ratingsListener);
            ratingsListener = null;
            Log.d(TAG, "removeListeners");
        }
    }

    public void getAllRatings(OnDataLoadListener<List<Rating>> listener) {
        Log.d(TAG, "getAllRatings");
        ratingsListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Log.d(TAG, "getAllRatings onDataChange: count=" + snapshot.getChildrenCount());
                    List<Rating> list = new ArrayList<>();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        Rating rating = child.getValue(Rating.class);
                        if (rating != null) {
                            rating.setId(child.getKey());
                            list.add(rating);
                        }
                    }
                    list.sort((a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
                    listener.onDataLoaded(list);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "getAllRatings cancelled: " + error.getCode() + " " + error.getMessage());
                    listener.onDataLoaded(new ArrayList<>());
                }
        };
        dbRef.addValueEventListener(ratingsListener);
    }
}
