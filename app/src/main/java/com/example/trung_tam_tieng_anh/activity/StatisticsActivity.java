package com.example.trung_tam_tieng_anh.activity;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.Attendance;
import com.example.trung_tam_tieng_anh.model.ClassRoom;
import com.example.trung_tam_tieng_anh.model.Course;
import com.example.trung_tam_tieng_anh.model.Student;
import com.example.trung_tam_tieng_anh.model.Teacher;
import com.example.trung_tam_tieng_anh.repository.AttendanceRepository;
import com.example.trung_tam_tieng_anh.repository.ClassRepository;
import com.example.trung_tam_tieng_anh.repository.CourseRepository;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.StudentRepository;
import com.example.trung_tam_tieng_anh.repository.TeacherRepository;

import java.util.ArrayList;

/**
 * Thống kê tổng quan cho Admin: số học viên, giáo viên, lớp, khóa học và tỉ lệ đi học.
 */
public class StatisticsActivity extends AppCompatActivity {

    TextView txtStudents, txtTeachers, txtClasses, txtCourses, txtAttendanceRate;

    /**
     * Khởi tạo màn thống kê và tải số liệu.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        txtStudents = findViewById(R.id.txtStudents);
        txtTeachers = findViewById(R.id.txtTeachers);
        txtClasses = findViewById(R.id.txtClasses);
        txtCourses = findViewById(R.id.txtCourses);
        txtAttendanceRate = findViewById(R.id.txtAttendanceRate);

        loadStats();
    }

    /**
     * Đếm số học viên, giáo viên, lớp, khóa học và tính tỉ lệ đi học trên toàn bộ bản ghi điểm danh.
     */
    private void loadStats() {
        new StudentRepository().getAllStudents(new DataCallback<ArrayList<Student>>() {
            @Override
            public void onSuccess(ArrayList<Student> data) {
                txtStudents.setText(String.valueOf(data.size()));
            }

            @Override
            public void onFailure(Exception e) {
                txtStudents.setText("—");
            }
        });

        new TeacherRepository().getAllTeachers(new DataCallback<ArrayList<Teacher>>() {
            @Override
            public void onSuccess(ArrayList<Teacher> data) {
                txtTeachers.setText(String.valueOf(data.size()));
            }

            @Override
            public void onFailure(Exception e) {
                txtTeachers.setText("—");
            }
        });

        new ClassRepository().getAllClasses(new DataCallback<ArrayList<ClassRoom>>() {
            @Override
            public void onSuccess(ArrayList<ClassRoom> data) {
                txtClasses.setText(String.valueOf(data.size()));
            }

            @Override
            public void onFailure(Exception e) {
                txtClasses.setText("—");
            }
        });

        new CourseRepository().getAllCourses(new DataCallback<ArrayList<Course>>() {
            @Override
            public void onSuccess(ArrayList<Course> data) {
                txtCourses.setText(String.valueOf(data.size()));
            }

            @Override
            public void onFailure(Exception e) {
                txtCourses.setText("—");
            }
        });

        new AttendanceRepository().getAll(new DataCallback<ArrayList<Attendance>>() {
            @Override
            public void onSuccess(ArrayList<Attendance> data) {
                if (data.isEmpty()) {
                    txtAttendanceRate.setText("—");
                    return;
                }
                int present = 0;
                for (Attendance a : data) {
                    if (Attendance.PRESENT.equals(a.getStatus())) present++;
                }
                int percent = Math.round(present * 100f / data.size());
                txtAttendanceRate.setText(percent + "%");
            }

            @Override
            public void onFailure(Exception e) {
                txtAttendanceRate.setText("—");
            }
        });
    }
}
