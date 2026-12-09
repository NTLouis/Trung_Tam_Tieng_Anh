package com.example.trung_tam_tieng_anh.activity;


import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.adapter.GradeAdapter;
import com.example.trung_tam_tieng_anh.model.Grade;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.GradeRepository;

import java.util.ArrayList;

/**
 * Bảng điểm của học viên trong lớp của mình (chỉ đọc).
 */
public class StudentGradeActivity extends BaseChildActivity {

    TextView txtTitle;
    ListView lvGrade;

    GradeRepository gradeRepository;
    String studentId, classId, className;

    /**
     * Hiển thị bảng điểm của học viên đang đăng nhập trong lớp của mình (nhận qua Intent).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_grade);

        gradeRepository = new GradeRepository();
        studentId = getIntent().getStringExtra("studentId");
        classId = getIntent().getStringExtra("classId");
        className = getIntent().getStringExtra("className");

        txtTitle = findViewById(R.id.txtTitle);
        lvGrade = findViewById(R.id.lvGrade);
        lvGrade.setEmptyView(findViewById(R.id.empty));
        txtTitle.setText("Bảng điểm - Lớp: " + className);

        gradeRepository.getGrades(studentId, classId, new DataCallback<ArrayList<Grade>>() {
            @Override
            public void onSuccess(ArrayList<Grade> data) {
                lvGrade.setAdapter(new GradeAdapter(StudentGradeActivity.this, R.layout.item_grade, data));
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(StudentGradeActivity.this, "Không tải được điểm: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
