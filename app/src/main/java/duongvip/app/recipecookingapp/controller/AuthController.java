package duongvip.app.recipecookingapp.controller;

import android.content.Context;
import android.util.Log;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import java.util.HashMap;
import java.util.Map;
import duongvip.app.recipecookingapp.utils.Constants;
import duongvip.app.recipecookingapp.utils.SharedPrefManager;

public class AuthController {
    private static final String TAG = "CookGuide_Auth";
    private final FirebaseAuth auth;

    public interface AuthCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    public AuthController() {
        auth = FirebaseAuth.getInstance();
        Log.d(TAG, "AuthController init — currentUser: "
            + (auth.getCurrentUser() != null ? auth.getCurrentUser().getEmail() : "null"));
    }

    public void login(String email, String password, AuthCallback callback) {
        Log.d(TAG, "login() → email=" + email);
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> {
                FirebaseUser user = result.getUser();
                Log.d(TAG, "login SUCCESS — uid=" + (user != null ? user.getUid() : "null")
                    + " displayName=" + (user != null ? user.getDisplayName() : "null"));
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "login FAILED — " + e.getClass().getSimpleName() + ": " + e.getMessage());
                callback.onFailure(getErrorMessage(e));
            });
    }

    public void register(String email, String password, String displayName, AuthCallback callback) {
        Log.d(TAG, "register() → email=" + email + " displayName=" + displayName);
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> {
                FirebaseUser user = result.getUser();
                if (user != null) {
                    Log.d(TAG, "register AUTH SUCCESS — uid=" + user.getUid());
                    UserProfileChangeRequest profileUpdate = new UserProfileChangeRequest.Builder()
                        .setDisplayName(displayName)
                        .build();
                    user.updateProfile(profileUpdate)
                        .addOnSuccessListener(r -> Log.d(TAG, "updateProfile SUCCESS"))
                        .addOnFailureListener(e -> Log.w(TAG, "updateProfile FAILED: " + e.getMessage()));
                    saveUserToDatabase(user.getUid(), email, displayName);
                    callback.onSuccess();
                } else {
                    Log.e(TAG, "register SUCCESS but user is null");
                    callback.onFailure("Đã có lỗi xảy ra. Vui lòng thử lại");
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "register FAILED — " + e.getClass().getSimpleName() + ": " + e.getMessage());
                callback.onFailure(getErrorMessage(e));
            });
    }

    private void saveUserToDatabase(String uid, String email, String name) {
        Log.d(TAG, "saveUserToDatabase() → uid=" + uid);
        Map<String, Object> userData = new HashMap<>();
        userData.put("uid", uid);
        userData.put("email", email);
        userData.put("displayName", name);
        userData.put("photoUrl", "");
        userData.put("phone", "");
        userData.put("role", "user");
        userData.put("isActive", true);
        userData.put("createdAt", ServerValue.TIMESTAMP);
        userData.put("updatedAt", ServerValue.TIMESTAMP);

        FirebaseDatabase.getInstance().getReference(Constants.DB_USERS)
            .child(uid).setValue(userData)
            .addOnSuccessListener(unused -> Log.d(TAG, "saveUserToDatabase SUCCESS"))
            .addOnFailureListener(e -> Log.e(TAG, "saveUserToDatabase FAILED: " + e.getMessage()));
    }

    public void forgotPassword(String email, AuthCallback callback) {
        Log.d(TAG, "forgotPassword() → email=" + email);
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "forgotPassword SUCCESS");
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "forgotPassword FAILED: " + e.getMessage());
                callback.onFailure(getErrorMessage(e));
            });
    }

    public void changePassword(String currentPassword, String newPassword, AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            Log.e(TAG, "changePassword FAILED — currentUser is null");
            callback.onFailure("Không tìm thấy thông tin người dùng");
            return;
        }
        Log.d(TAG, "changePassword() → uid=" + user.getUid());
        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), currentPassword);
        user.reauthenticate(credential)
            .addOnSuccessListener(unused -> {
                Log.d(TAG, "reauthenticate SUCCESS, updating password...");
                user.updatePassword(newPassword)
                    .addOnSuccessListener(r -> {
                        Log.d(TAG, "updatePassword SUCCESS");
                        callback.onSuccess();
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "updatePassword FAILED: " + e.getMessage());
                        callback.onFailure(e.getMessage());
                    });
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "reauthenticate FAILED: " + e.getMessage());
                callback.onFailure("Mật khẩu hiện tại không đúng");
            });
    }

    public void logout(Context context) {
        Log.d(TAG, "logout() — clearing session");
        auth.signOut();
        SharedPrefManager.getInstance(context).clearSession();
    }

    private String getErrorMessage(Exception e) {
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Email hoặc mật khẩu không đúng";
        } else if (e instanceof FirebaseAuthUserCollisionException) {
            return "Email này đã được đăng ký";
        } else if (e instanceof FirebaseAuthWeakPasswordException) {
            return "Mật khẩu phải có ít nhất 6 ký tự";
        } else if (e instanceof FirebaseAuthInvalidUserException) {
            return "Tài khoản không tồn tại";
        }
        return "Đã có lỗi xảy ra. Vui lòng thử lại";
    }
}
