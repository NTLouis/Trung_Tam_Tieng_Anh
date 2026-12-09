package com.example.trung_tam_tieng_anh.activity;


import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.UserRepository;
import com.example.trung_tam_tieng_anh.validation.FormValidator;
import com.example.trung_tam_tieng_anh.validation.MatchRule;
import com.example.trung_tam_tieng_anh.validation.MinLengthRule;
import com.example.trung_tam_tieng_anh.validation.RequiredRule;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Buộc đổi mật khẩu ở lần đăng nhập đầu (khi tài khoản do Admin cấp còn mật khẩu tạm).
 * Đổi xong -> tắt cờ mustChangePassword trên Firestore -> vào màn chính theo vai trò.
 */
public class ChangePasswordActivity extends AppCompatActivity {

    EditText edtNewPassword, edtConfirmPassword;
    Button btnSavePassword;

    FirebaseAuth auth;
    UserRepository userRepository;
    String role;
    FormValidator form = new FormValidator();

    /**
     * Khởi tạo form đổi mật khẩu: mật khẩu mới ≥ 6 ký tự, ô xác nhận phải trùng khớp.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        auth = FirebaseAuth.getInstance();
        userRepository = new UserRepository();
        role = getIntent().getStringExtra("role");

        edtNewPassword = findViewById(R.id.edtNewPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnSavePassword = findViewById(R.id.btnSavePassword);

        form.add(edtNewPassword,
                new RequiredRule("Vui lòng nhập mật khẩu mới"),
                new MinLengthRule(6, "Mật khẩu tối thiểu 6 ký tự"));
        // Sửa ô Mật khẩu mới sau khi đã nhập Xác nhận -> ô Xác nhận được kiểm tra lại luôn
        form.add(edtConfirmPassword,
                new RequiredRule("Vui lòng nhập lại mật khẩu"),
                new MatchRule(edtNewPassword, "Mật khẩu xác nhận không khớp"))
                .revalidateWhenChanged(edtNewPassword);

        btnSavePassword.setOnClickListener(v -> form.validateAll(this::doChangePassword));
    }

    /**
     * Đổi mật khẩu của tài khoản đang đăng nhập (Firebase Auth updatePassword),
     * sau đó tắt cờ mustChangePassword trong users/{uid} và chuyển về trang chủ theo vai trò.
     */
    private void doChangePassword() {
        String newPass = edtNewPassword.getText().toString().trim();

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại", Toast.LENGTH_LONG).show();
            LoginActivity.logout(this);
            return;
        }

        btnSavePassword.setEnabled(false);
        // Firebase Auth API: cập nhật mật khẩu của tài khoản đang đăng nhập
        user.updatePassword(newPass)
                .addOnSuccessListener(unused ->
                        userRepository.setMustChangePassword(user.getUid(), false, new DataCallback<Void>() {
                            @Override
                            public void onSuccess(Void data) {
                                Toast.makeText(ChangePasswordActivity.this,
                                        "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show();
                                LoginActivity.goToHome(ChangePasswordActivity.this, role);
                            }

                            @Override
                            public void onFailure(Exception e) {
                                // Mật khẩu đã đổi thành công, chỉ là chưa tắt được cờ -> vẫn cho vào,
                                // lần sau đăng nhập sẽ lại yêu cầu đổi (không nguy hiểm).
                                Toast.makeText(ChangePasswordActivity.this,
                                        "Đã đổi mật khẩu nhưng chưa cập nhật được trạng thái: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                                LoginActivity.goToHome(ChangePasswordActivity.this, role);
                            }
                        }))
                .addOnFailureListener(e -> {
                    btnSavePassword.setEnabled(true);
                    Toast.makeText(this, "Đổi mật khẩu thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
