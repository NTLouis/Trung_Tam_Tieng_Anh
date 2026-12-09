package com.example.trung_tam_tieng_anh.activity;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.ClassRoom;
import com.example.trung_tam_tieng_anh.model.Student;
import com.example.trung_tam_tieng_anh.repository.ClassRepository;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.StudentRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Màn chính Học viên (chỉ đọc): xem hồ sơ, lớp, lịch học; mở bảng điểm và lịch sử điểm danh của mình.
 */
public class StudentHomeActivity extends AppCompatActivity {

    TextView txtName, txtCode, txtEmail, txtLevel, txtClass, txtSchedule;
    Button btnGrades, btnAttendance, btnAssignments, btnLogout;

    StudentRepository studentRepository;
    ClassRepository classRepository;
    Student student;

    /**
     * Trang chủ học viên: hồ sơ, lớp, lịch học và các nút Bài tập, Bảng điểm, Điểm danh, Đăng xuất.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_home);

        studentRepository = new StudentRepository();
        classRepository = new ClassRepository();

        txtName = findViewById(R.id.txtName);
        txtCode = findViewById(R.id.txtCode);
        txtEmail = findViewById(R.id.txtEmail);
        txtLevel = findViewById(R.id.txtLevel);
        txtClass = findViewById(R.id.txtClass);
        txtSchedule = findViewById(R.id.txtSchedule);
        btnGrades = findViewById(R.id.btnGrades);
        btnAttendance = findViewById(R.id.btnAttendance);
        btnAssignments = findViewById(R.id.btnAssignments);
        btnLogout = findViewById(R.id.btnLogout);

        btnLogout.setOnClickListener(v -> LoginActivity.logout(StudentHomeActivity.this));

        btnAssignments.setOnClickListener(v -> {
            if (student == null) return;
            Intent i = new Intent(this, StudentAssignmentsActivity.class);
            i.putExtra("studentId", student.getId());
            i.putExtra("studentName", student.getStudentName());
            i.putExtra("classId", student.getClassId());
            startActivity(i);
        });

        btnGrades.setOnClickListener(v -> {
            if (student == null) return;
            Intent i = new Intent(this, StudentGradeActivity.class);
            i.putExtra("studentId", student.getId());
            i.putExtra("classId", student.getClassId());
            i.putExtra("className", student.getClassName());
            startActivity(i);
        });

        btnAttendance.setOnClickListener(v -> {
            if (student == null) return;
            Intent i = new Intent(this, StudentAttendanceActivity.class);
            i.putExtra("studentId", student.getId());
            startActivity(i);
        });

        loadProfile();
    }

    /**
     * Tìm hồ sơ học viên theo uid của tài khoản đang đăng nhập (StudentRepository.getStudentByUid),
     * rồi tải thông tin lớp (ClassRepository.getClassById) để hiện lịch học.
     */
    private void loadProfile() {
        // Firebase Auth API: lấy tài khoản học viên đang đăng nhập
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            LoginActivity.logout(this);
            return;
        }
        txtEmail.setText("Email: " + user.getEmail());

        studentRepository.getStudentByUid(user.getUid(), new DataCallback<Student>() {
            @Override
            public void onSuccess(Student data) {
                if (data == null) {
                    Toast.makeText(StudentHomeActivity.this,
                            "Chưa tìm thấy hồ sơ học viên của bạn. Liên hệ trung tâm.",
                            Toast.LENGTH_LONG).show();
                    return;
                }
                student = data;
                txtName.setText("Họ tên: " + student.getStudentName());
                txtCode.setText("Mã HV: " + student.getStudentCode());
                txtLevel.setText("Trình độ: " + student.getLevel());
                txtClass.setText("Lớp: " + student.getClassName());

                // Lấy lịch học từ lớp
                classRepository.getClassById(student.getClassId(), new DataCallback<ClassRoom>() {
                    @Override
                    public void onSuccess(ClassRoom c) {
                        txtSchedule.setText("Lịch học: " + (c != null ? c.getSchedule() : "—"));
                    }

                    @Override
                    public void onFailure(Exception e) {
                        txtSchedule.setText("Lịch học: —");
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(StudentHomeActivity.this, "Không tải được hồ sơ: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
