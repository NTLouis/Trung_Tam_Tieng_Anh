package com.example.trung_tam_tieng_anh.activity;


import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.adapter.AttendanceHistoryAdapter;
import com.example.trung_tam_tieng_anh.model.Attendance;
import com.example.trung_tam_tieng_anh.repository.AttendanceRepository;
import com.example.trung_tam_tieng_anh.repository.DataCallback;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Lịch sử điểm danh của học viên (chỉ đọc), mới nhất lên đầu.
 */
public class StudentAttendanceActivity extends BaseChildActivity {

    TextView txtTitle;
    ListView lvAttendance;

    AttendanceRepository attendanceRepository;
    String studentId;

    /**
     * Hiển thị lịch sử điểm danh của học viên (nhận qua Intent), ngày mới nhất ở trên cùng.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_attendance);

        attendanceRepository = new AttendanceRepository();
        studentId = getIntent().getStringExtra("studentId");

        txtTitle = findViewById(R.id.txtTitle);
        lvAttendance = findViewById(R.id.lvAttendance);
        lvAttendance.setEmptyView(findViewById(R.id.empty));

        attendanceRepository.getByStudentId(studentId, new DataCallback<ArrayList<Attendance>>() {
            @Override
            public void onSuccess(ArrayList<Attendance> data) {
                // Sắp xếp theo ngày giảm dần (yyyy-MM-dd so sánh chuỗi = đúng thứ tự thời gian)
                Collections.sort(data, (a, b) -> b.getDate().compareTo(a.getDate()));
                lvAttendance.setAdapter(new AttendanceHistoryAdapter(StudentAttendanceActivity.this,
                        R.layout.item_attendance_history, data));
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(StudentAttendanceActivity.this, "Không tải được điểm danh: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
