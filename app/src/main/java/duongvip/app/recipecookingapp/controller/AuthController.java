package duongvip.app.recipecookingapp.controller;

import android.content.Context;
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
    private final FirebaseAuth auth;

    public interface AuthCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    public AuthController() {
        auth = FirebaseAuth.getInstance();
    }

    public void login(String email, String password, AuthCallback callback) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> callback.onSuccess())
            .addOnFailureListener(e -> callback.onFailure(getErrorMessage(e)));
    }

    public void register(String email, String password, String displayName, AuthCallback callback) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> {
                FirebaseUser user = result.getUser();
                if (user != null) {
                    UserProfileChangeRequest profileUpdate = new UserProfileChangeRequest.Builder()
                        .setDisplayName(displayName)
                        .build();
                    user.updateProfile(profileUpdate);
                    saveUserToDatabase(user.getUid(), email, displayName);
                    callback.onSuccess();
                }
            })
            .addOnFailureListener(e -> callback.onFailure(getErrorMessage(e)));
    }

    private void saveUserToDatabase(String uid, String email, String name) {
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
            .child(uid).setValue(userData);
    }

    public void forgotPassword(String email, AuthCallback callback) {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener(unused -> callback.onSuccess())
            .addOnFailureListener(e -> callback.onFailure(getErrorMessage(e)));
    }

    public void changePassword(String currentPassword, String newPassword, AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            callback.onFailure("Không tìm thấy thông tin người dùng");
            return;
        }
        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), currentPassword);
        user.reauthenticate(credential)
            .addOnSuccessListener(unused -> {
                user.updatePassword(newPassword)
                    .addOnSuccessListener(r -> callback.onSuccess())
                    .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
            })
            .addOnFailureListener(e -> callback.onFailure("Mật khẩu hiện tại không đúng"));
    }

    public void logout(Context context) {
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
