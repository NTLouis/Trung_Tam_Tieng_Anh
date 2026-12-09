package com.example.trung_tam_tieng_anh.activity;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.adapter.StudentAdapter;
import com.example.trung_tam_tieng_anh.model.Student;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.StudentRepository;

import java.util.ArrayList;

/**
 * Danh sách học viên của một lớp (mở từ màn Giáo viên).
 * Nút "Điểm danh" -> điểm danh cả lớp; chạm một học viên -> nhập điểm cho học viên đó.
 */
public class ClassStudentsActivity extends BaseChildActivity {

    TextView txtTitle;
    Button btnAttendance, btnAssignments, btnDashboard;
    ListView lvStudent;

    StudentRepository studentRepository;
    String classId, className;

    /**
     * Nhận lớp qua Intent và hiển thị học viên của lớp.
     * Các nút mở Điểm danh, Bài tập, Tình trạng lớp; chạm một học viên để nhập điểm.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_students);

        studentRepository = new StudentRepository();
        classId = getIntent().getStringExtra("classId");
        className = getIntent().getStringExtra("className");

        txtTitle = findViewById(R.id.txtTitle);
        btnAttendance = findViewById(R.id.btnAttendance);
        btnAssignments = findViewById(R.id.btnAssignments);
        btnDashboard = findViewById(R.id.btnDashboard);
        lvStudent = findViewById(R.id.lvStudent);

        txtTitle.setText("Lớp: " + className);

        btnAttendance.setOnClickListener(v -> {
            Intent i = new Intent(ClassStudentsActivity.this, AttendanceActivity.class);
            i.putExtra("classId", classId);
            i.putExtra("className", className);
            startActivity(i);
        });

        btnAssignments.setOnClickListener(v -> {
            Intent i = new Intent(ClassStudentsActivity.this, AssignmentListActivity.class);
            i.putExtra("classId", classId);
            i.putExtra("className", className);
            startActivity(i);
        });

        btnDashboard.setOnClickListener(v -> {
            Intent i = new Intent(ClassStudentsActivity.this, ClassDashboardActivity.class);
            i.putExtra("classId", classId);
            i.putExtra("className", className);
            startActivity(i);
        });

        lvStudent.setOnItemClickListener((parent, view, position, id) -> {
            Student s = (Student) parent.getItemAtPosition(position);
            Intent i = new Intent(ClassStudentsActivity.this, GradeActivity.class);
            i.putExtra("studentId", s.getId());
            i.putExtra("studentName", s.getStudentName());
            i.putExtra("classId", classId);
            i.putExtra("className", className);
            startActivity(i);
        });

        loadStudents();
    }

    /**
     * Tải học viên của lớp (StudentRepository.getStudentsByClassId) và hiển thị.
     */
    private void loadStudents() {
        studentRepository.getStudentsByClassId(classId, new DataCallback<ArrayList<Student>>() {
            @Override
            public void onSuccess(ArrayList<Student> data) {
                lvStudent.setAdapter(new StudentAdapter(ClassStudentsActivity.this, R.layout.item_student, data));
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(ClassStudentsActivity.this, "Không tải được học viên: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
