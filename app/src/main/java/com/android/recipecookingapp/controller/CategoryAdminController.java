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
import com.android.recipecookingapp.model.Category;
import com.android.recipecookingapp.utils.Constants;

public class CategoryAdminController {
    private static final String TAG = "CookGuide_CatAdmin";
    private final DatabaseReference dbRef;
    private ValueEventListener categoriesListener;

    public interface ActionCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public CategoryAdminController() {
        dbRef = FirebaseDatabase.getInstance().getReference(Constants.DB_CATEGORIES);
        Log.d(TAG, "CategoryAdminController init");
    }

    public void removeListeners() {
        if (categoriesListener != null) {
            dbRef.removeEventListener(categoriesListener);
            categoriesListener = null;
            Log.d(TAG, "removeListeners");
        }
    }

    public void getAllCategories(OnDataLoadListener<List<Category>> listener) {
        Log.d(TAG, "getAllCategories");
        categoriesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d(TAG, "getAllCategories onDataChange: count=" + snapshot.getChildrenCount());
                List<Category> list = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Category cat = child.getValue(Category.class);
                    if (cat != null) {
                        cat.setId(child.getKey());
                        list.add(cat);
                    }
                }
                listener.onDataLoaded(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "getAllCategories cancelled: " + error.getCode() + " " + error.getMessage());
                listener.onDataLoaded(new ArrayList<>());
            }
        };
        dbRef.addValueEventListener(categoriesListener);
    }

    public void addCategory(Category category, ActionCallback callback) {
        String key = dbRef.push().getKey();
        if (key == null) { callback.onFailure("Không tạo được ID"); return; }
        category.setId(key);
        Log.d(TAG, "addCategory: key=" + key + " name=" + category.getName());
        dbRef.child(key).setValue(category)
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "addCategory success: " + key);
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "addCategory failed: " + e.getMessage());
                callback.onFailure(e.getMessage());
            });
    }

    public void updateCategory(Category category, ActionCallback callback) {
        Log.d(TAG, "updateCategory: id=" + category.getId());
        dbRef.child(category.getId()).setValue(category)
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "updateCategory success: " + category.getId());
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "updateCategory failed: " + e.getMessage());
                callback.onFailure(e.getMessage());
            });
    }

    public void deleteCategory(String categoryId, ActionCallback callback) {
        Log.d(TAG, "deleteCategory: id=" + categoryId);
        dbRef.child(categoryId).removeValue()
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "deleteCategory success: " + categoryId);
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "deleteCategory failed: " + e.getMessage());
                callback.onFailure(e.getMessage());
            });
    }
}
