package com.example.trung_tam_tieng_anh.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trung_tam_tieng_anh.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Màn chính của Quản trị viên: lối vào các chức năng quản lý + thống kê + đăng xuất.
 */
public class AdminHomeActivity extends AppCompatActivity {

    /**
     * Trang chủ quản trị: hiển thị email đang đăng nhập và gắn các nút mở từng chức năng quản lý.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        TextView txtWelcome = findViewById(R.id.txtWelcome);
        // Firebase Auth API: lấy tài khoản đang đăng nhập để hiện email
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            txtWelcome.setText("Quản trị viên\n" + user.getEmail());
        }

        open(R.id.btnManageStudents, MainActivity.class);
        open(R.id.btnManageTeachers, TeacherListActivity.class);
        open(R.id.btnManageSubjects, SubjectListActivity.class);
        open(R.id.btnManageCourses, CourseListActivity.class);
        open(R.id.btnManageClasses, ClassListActivity.class);
        open(R.id.btnStatistics, StatisticsActivity.class);

        Button btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LoginActivity.logout(AdminHomeActivity.this);
            }
        });
    }

    /**
     * Gắn sự kiện cho một nút: bấm thì mở màn hình target.
     * @param buttonId id nút trên layout
     * @param target lớp Activity cần mở
     */
    private void open(int buttonId, Class<?> target) {
        Button b = findViewById(buttonId);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AdminHomeActivity.this, target));
            }
        });
    }
}
