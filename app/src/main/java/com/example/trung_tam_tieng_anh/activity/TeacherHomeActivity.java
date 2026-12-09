package com.example.trung_tam_tieng_anh.activity;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.adapter.ClassAdapter;
import com.example.trung_tam_tieng_anh.model.ClassRoom;
import com.example.trung_tam_tieng_anh.repository.ClassRepository;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;

/**
 * Màn chính Giáo viên: danh sách lớp mình phụ trách (lọc theo uid đăng nhập).
 * Chạm một lớp -> xem danh sách học viên (điểm / điểm danh).
 */
public class TeacherHomeActivity extends AppCompatActivity {

    TextView txtWelcome;
    ListView lvClass;
    Button btnLogout;

    ClassRepository classRepository;

    /**
     * Trang chủ giáo viên: email đang đăng nhập và danh sách lớp mình phụ trách;
     * chạm một lớp để mở danh sách học viên của lớp.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_home);

        classRepository = new ClassRepository();

        txtWelcome = findViewById(R.id.txtWelcome);
        lvClass = findViewById(R.id.lvClass);
        lvClass.setEmptyView(findViewById(R.id.empty));
        btnLogout = findViewById(R.id.btnLogout);

        // Firebase Auth API: lấy tài khoản giáo viên đang đăng nhập
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            txtWelcome.setText("Giáo viên\n" + user.getEmail());
        }

        lvClass.setOnItemClickListener((parent, view, position, id) -> {
            ClassRoom cls = (ClassRoom) parent.getItemAtPosition(position);
            Intent i = new Intent(TeacherHomeActivity.this, ClassStudentsActivity.class);
            i.putExtra("classId", cls.getId());
            i.putExtra("className", cls.getName());
            startActivity(i);
        });

        btnLogout.setOnClickListener(v -> LoginActivity.logout(TeacherHomeActivity.this));

        loadMyClasses();
    }

    /**
     * Tải các lớp có teacherUid bằng uid tài khoản đang đăng nhập (ClassRepository.getClassesByTeacherUid).
     */
    private void loadMyClasses() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            LoginActivity.logout(this);
            return;
        }
        classRepository.getClassesByTeacherUid(user.getUid(), new DataCallback<ArrayList<ClassRoom>>() {
            @Override
            public void onSuccess(ArrayList<ClassRoom> data) {
                lvClass.setAdapter(new ClassAdapter(TeacherHomeActivity.this, R.layout.item_class, data));
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(TeacherHomeActivity.this, "Không tải được lớp: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
