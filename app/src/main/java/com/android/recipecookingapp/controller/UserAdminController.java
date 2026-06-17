package com.android.recipecookingapp.controller;

import android.util.Log;
import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.android.recipecookingapp.interfaces.OnDataLoadListener;
import com.android.recipecookingapp.model.User;
import com.android.recipecookingapp.utils.Constants;

public class UserAdminController {
    private static final String TAG = "CookGuide_UserAdmin";
    private final DatabaseReference dbRef;
    private ValueEventListener usersListener;

    public interface ActionCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public UserAdminController() {
        dbRef = FirebaseDatabase.getInstance().getReference(Constants.DB_USERS);
        Log.d(TAG, "UserAdminController init");
    }

    public void removeListeners() {
        if (usersListener != null) {
            dbRef.removeEventListener(usersListener);
            usersListener = null;
            Log.d(TAG, "removeListeners");
        }
    }

    public void getAllUsers(OnDataLoadListener<List<User>> listener) {
        Log.d(TAG, "getAllUsers");
        usersListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d(TAG, "getAllUsers onDataChange: count=" + snapshot.getChildrenCount());
                List<User> list = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    User user = child.getValue(User.class);
                    if (user != null) {
                        user.setUid(child.getKey());
                        list.add(user);
                    }
                }
                // Admin accounts first, then sort by name
                list.sort((a, b) -> {
                    boolean aIsAdmin = "admin".equals(a.getRole());
                    boolean bIsAdmin = "admin".equals(b.getRole());
                    if (aIsAdmin && !bIsAdmin) return -1;
                    if (!aIsAdmin && bIsAdmin) return 1;
                    String nameA = a.getDisplayName() != null ? a.getDisplayName() : "";
                    String nameB = b.getDisplayName() != null ? b.getDisplayName() : "";
                    return nameA.compareToIgnoreCase(nameB);
                });
                listener.onDataLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "getAllUsers cancelled: " + error.getCode() + " " + error.getMessage());
                listener.onDataLoaded(new ArrayList<>());
            }
        };
        dbRef.addValueEventListener(usersListener);
    }

    public void updateUser(String uid, String displayName, String role, ActionCallback callback) {
        Log.d(TAG, "updateUser: uid=" + uid + " role=" + role);
        Map<String, Object> update = new HashMap<>();
        update.put("displayName", displayName);
        update.put("role", role);
        update.put("updatedAt", System.currentTimeMillis());
        dbRef.child(uid).updateChildren(update)
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "updateUser success: uid=" + uid);
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "updateUser failed: " + e.getMessage());
                callback.onFailure(e.getMessage());
            });
    }

    public void deleteUser(String uid, ActionCallback callback) {
        Log.d(TAG, "deleteUser: uid=" + uid);
        dbRef.child(uid).removeValue()
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "deleteUser success: uid=" + uid);
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "deleteUser failed: " + e.getMessage());
                callback.onFailure(e.getMessage());
            });
    }

    public void setUserActive(String uid, boolean isActive, ActionCallback callback) {
        Log.d(TAG, "setUserActive: uid=" + uid + " isActive=" + isActive);
        Map<String, Object> update = new HashMap<>();
        update.put("isActive", isActive);
        update.put("updatedAt", System.currentTimeMillis());
        dbRef.child(uid).updateChildren(update)
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "setUserActive success: uid=" + uid);
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "setUserActive failed: " + e.getMessage());
                callback.onFailure(e.getMessage());
            });
    }
}
