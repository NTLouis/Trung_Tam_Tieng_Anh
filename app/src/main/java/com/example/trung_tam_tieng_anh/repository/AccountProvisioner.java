package com.example.trung_tam_tieng_anh.repository;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Cấp tài khoản đăng nhập cho Học viên/Giáo viên khi Admin thêm hồ sơ.
 *
 * Vấn đề: createUserWithEmailAndPassword sẽ tự đăng nhập vào tài khoản mới, đá phiên Admin ra.
 * Giải pháp: dùng một FirebaseApp phụ ("secondary") để tạo tài khoản, rồi đăng xuất app phụ đó.
 * Phiên Admin ở app chính không hề bị ảnh hưởng.
 */
public class AccountProvisioner {

    /** Mật khẩu tạm mặc định; người dùng buộc đổi ở lần đăng nhập đầu. */
    public static final String DEFAULT_PASSWORD = "123456";

    private static final String SECONDARY_APP = "secondary";

    /**
     * Lấy FirebaseAuth của FirebaseApp phụ tên "secondary" (tạo mới nếu chưa có).
     * App phụ dùng chung cấu hình với app chính nhưng có phiên đăng nhập riêng,
     * nhờ vậy tạo tài khoản mới không làm đăng xuất quản trị viên.
     * @param context context để khởi tạo FirebaseApp
     * @return FirebaseAuth của app phụ
     */
    private static FirebaseAuth secondaryAuth(Context context) {
        FirebaseApp secondaryApp;
        try {
            secondaryApp = FirebaseApp.getInstance(SECONDARY_APP);
        } catch (IllegalStateException notInitialized) {
            // Firebase API: khởi tạo FirebaseApp thứ hai với cùng cấu hình của app chính
            secondaryApp = FirebaseApp.initializeApp(
                    context.getApplicationContext(),
                    FirebaseApp.getInstance().getOptions(),
                    SECONDARY_APP);
        }
        return FirebaseAuth.getInstance(secondaryApp);
    }

    /**
     * Tạo tài khoản Auth (bằng app phụ) + ghi hồ sơ vai trò vào users/{uid}.
     * Trả về uid qua callback để caller gắn vào hồ sơ Student/Teacher.
     */
    public static void provision(Context context, String email, String role,
                                 @NonNull DataCallback<String> callback) {
        FirebaseAuth secondaryAuth = secondaryAuth(context);
        // Firebase Auth API: tạo tài khoản Email/Password trên app phụ (không ảnh hưởng phiên của admin)
        secondaryAuth.createUserWithEmailAndPassword(email, DEFAULT_PASSWORD)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    secondaryAuth.signOut();
                    writeUserDoc(uid, email, role, true, callback);
                })
                .addOnFailureListener(e -> {
                    secondaryAuth.signOut();
                    callback.onFailure(e);
                });
    }

    /**
     * Ghi hồ sơ vai trò của tài khoản vào users/{uid}.
     * Firestore API: collection("users").document(uid).set(email, role, mustChangePassword).
     * @param uid mã tài khoản vừa tạo
     * @param email email đăng nhập
     * @param role vai trò: admin / teacher / student
     * @param mustChange true nếu bắt buộc đổi mật khẩu ở lần đăng nhập đầu
     * @param callback onSuccess(uid) khi ghi xong, onFailure(e) khi lỗi
     */
    private static void writeUserDoc(String uid, String email, String role, boolean mustChange,
                                     @NonNull DataCallback<String> callback) {
        Map<String, Object> userDoc = new HashMap<>();
        userDoc.put("email", email);
        userDoc.put("role", role);
        userDoc.put("mustChangePassword", mustChange);
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .set(userDoc)
                .addOnSuccessListener(unused -> callback.onSuccess(uid))
                .addOnFailureListener(callback::onFailure);
    }
}
