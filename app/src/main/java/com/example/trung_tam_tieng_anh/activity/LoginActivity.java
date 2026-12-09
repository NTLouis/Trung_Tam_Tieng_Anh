package com.example.trung_tam_tieng_anh.activity;


import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.User;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.UserRepository;
import com.example.trung_tam_tieng_anh.validation.EmailRule;
import com.example.trung_tam_tieng_anh.validation.FormValidator;
import com.example.trung_tam_tieng_anh.validation.RequiredRule;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Màn đăng nhập: email/mật khẩu qua Firebase Auth.
 * Sau khi đăng nhập -> đọc role từ users/{uid} -> sang màn chính theo vai trò.
 * Nếu tài khoản còn cờ mustChangePassword -> buộc đổi mật khẩu trước.
 */
public class LoginActivity extends AppCompatActivity {

    EditText edtEmail, edtPassword;
    Button btnLogin;
    ProgressBar progressBar;

    FirebaseAuth auth;
    UserRepository userRepository;
    FormValidator form = new FormValidator();

    /**
     * Khởi tạo form đăng nhập: email bắt buộc và đúng định dạng, mật khẩu bắt buộc.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        userRepository = new UserRepository();

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);

        // Kiểm tra ngay khi rời ô; không báo quy tắc độ dài mật khẩu ở màn đăng nhập
        form.add(edtEmail, new RequiredRule("Vui lòng nhập email"), new EmailRule());
        form.add(edtPassword, new RequiredRule("Vui lòng nhập mật khẩu"));

        btnLogin.setOnClickListener(v -> form.validateAll(this::doLogin));
    }

    /**
     * Đã có phiên đăng nhập từ trước thì bỏ qua form: đọc vai trò và vào thẳng trang chủ.
     */
    @Override
    protected void onStart() {
        super.onStart();
        // Nếu đã đăng nhập từ trước (mở lại app) thì vào thẳng, khỏi nhập lại
        FirebaseUser current = auth.getCurrentUser();
        if (current != null) {
            setLoading(true);
            loadRoleAndRoute(current.getUid());
        }
    }

    /**
     * Đăng nhập bằng Firebase Auth; thành công thì đọc vai trò để điều hướng.
     */
    private void doLogin() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        setLoading(true);
        // Firebase Auth API: đăng nhập bằng email / mật khẩu
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> loadRoleAndRoute(result.getUser().getUid()))
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "Đăng nhập thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    /** Đọc vai trò từ Firestore rồi điều hướng. */
    private void loadRoleAndRoute(String uid) {
        userRepository.getUser(uid, new DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                setLoading(false);
                if (user == null || TextUtils.isEmpty(user.getRole())) {
                    Toast.makeText(LoginActivity.this,
                            "Tài khoản chưa được gán vai trò. Liên hệ quản trị viên.",
                            Toast.LENGTH_LONG).show();
                    auth.signOut();
                    return;
                }
                if (user.isMustChangePassword()) {
                    Intent i = new Intent(LoginActivity.this, ChangePasswordActivity.class);
                    i.putExtra("role", user.getRole());
                    startActivity(i);
                    finish();
                } else {
                    goToHome(LoginActivity.this, user.getRole());
                }
            }

            @Override
            public void onFailure(Exception e) {
                setLoading(false);
                Toast.makeText(LoginActivity.this, e.getMessage(), Toast.LENGTH_LONG).show();
                auth.signOut();
            }
        });
    }

    /**
     * Hiện / ẩn vòng chờ và khóa nút Đăng nhập trong lúc gọi Firebase.
     * @param loading true khi đang xử lý
     */
    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!loading);
    }

    // ---- Điều hướng dùng chung cho cả LoginActivity và ChangePasswordActivity ----

    /** Mở màn chính tương ứng vai trò và xóa back-stack. */
    public static void goToHome(Activity ctx, String role) {
        Intent i;
        switch (role) {
            case User.ROLE_ADMIN:
                i = new Intent(ctx, AdminHomeActivity.class);
                break;
            case User.ROLE_TEACHER:
                i = new Intent(ctx, TeacherHomeActivity.class);
                break;
            case User.ROLE_STUDENT:
                i = new Intent(ctx, StudentHomeActivity.class);
                break;
            default:
                Toast.makeText(ctx, "Vai trò không hợp lệ: " + role, Toast.LENGTH_LONG).show();
                return;
        }
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        ctx.startActivity(i);
        ctx.finish();
    }

    /** Đăng xuất và quay về màn đăng nhập (dùng chung cho các màn Home). */
    public static void logout(Activity ctx) {
        // Firebase Auth API: đăng xuất phiên hiện tại
        FirebaseAuth.getInstance().signOut();
        Intent i = new Intent(ctx, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        ctx.startActivity(i);
        ctx.finish();
    }
}
