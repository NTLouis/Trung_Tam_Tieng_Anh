package com.example.trung_tam_tieng_anh.repository;

import androidx.annotation.NonNull;

import com.example.trung_tam_tieng_anh.model.User;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Truy cập collection "users" trên Firestore.
 * Đây là lớp thay thế vai trò của DatabaseHelper (SQLite) cho phần tài khoản.
 */
public class UserRepository {

    public static final String COLLECTION = "users";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** Đọc hồ sơ tài khoản theo uid để biết vai trò (role). */
    public void getUser(String uid, @NonNull DataCallback<User> callback) {
        db.collection(COLLECTION)
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        User user = doc.toObject(User.class);
                        if (user != null) {
                            user.setUid(doc.getId());
                        }
                        callback.onSuccess(user);
                    } else {
                        callback.onFailure(new Exception(
                                "Không tìm thấy hồ sơ tài khoản (users/" + uid + "). "
                                        + "Hãy tạo document này trên Firestore."));
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }

    /** Bật/tắt cờ buộc đổi mật khẩu. */
    public void setMustChangePassword(String uid, boolean value, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(uid)
                .update("mustChangePassword", value)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Xóa hồ sơ vai trò (dùng khi Admin xóa Học viên/Giáo viên).
     */
    public void deleteUserDoc(String uid, @NonNull DataCallback<Void> callback) {
        if (uid == null || uid.isEmpty()) {
            callback.onSuccess(null);
            return;
        }
        db.collection(COLLECTION)
                .document(uid)
                .delete()
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}
