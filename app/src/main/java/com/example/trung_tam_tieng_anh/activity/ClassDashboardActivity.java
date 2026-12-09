package com.example.trung_tam_tieng_anh.activity;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.Assignment;
import com.example.trung_tam_tieng_anh.model.Attendance;
import com.example.trung_tam_tieng_anh.model.Student;
import com.example.trung_tam_tieng_anh.model.Submission;
import com.example.trung_tam_tieng_anh.repository.AssignmentRepository;
import com.example.trung_tam_tieng_anh.repository.AttendanceRepository;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.StudentRepository;
import com.example.trung_tam_tieng_anh.repository.SubmissionRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Bảng "Tình trạng lớp" cho Giáo viên: sĩ số, số bài tập, bài quá hạn còn thiếu nộp,
 * tỉ lệ đi học, và tóm tắt việc cần xử lý.
 */
public class ClassDashboardActivity extends BaseChildActivity {

    TextView txtTitle, txtClassSize, txtAssignments, txtOverdue, txtAttendanceRate, txtIssues;

    String classId, className;
    int classSize = 0;

    private final SimpleDateFormat dayFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    /**
     * Nhận lớp qua Intent và tải hai phần của bảng Tình trạng lớp.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_dashboard);

        classId = getIntent().getStringExtra("classId");
        className = getIntent().getStringExtra("className");

        txtTitle = findViewById(R.id.txtTitle);
        txtClassSize = findViewById(R.id.txtClassSize);
        txtAssignments = findViewById(R.id.txtAssignments);
        txtOverdue = findViewById(R.id.txtOverdue);
        txtAttendanceRate = findViewById(R.id.txtAttendanceRate);
        txtIssues = findViewById(R.id.txtIssues);
        txtTitle.setText("Tình trạng lớp: " + className);

        loadAssignmentsPart();
        loadAttendancePart();
    }

    /**
     * Phần bài tập: sĩ số, số bài tập, số bài đã quá hạn mà còn học viên chưa nộp và tổng lượt còn thiếu.
     * Đọc students, assignments, submissions theo lớp rồi tổng hợp.
     */
    private void loadAssignmentsPart() {
        new StudentRepository().getStudentsByClassId(classId, new DataCallback<ArrayList<Student>>() {
            @Override
            public void onSuccess(ArrayList<Student> students) {
                classSize = students.size();
                txtClassSize.setText(String.valueOf(classSize));

                new AssignmentRepository().getByClassId(classId, new DataCallback<ArrayList<Assignment>>() {
                    @Override
                    public void onSuccess(ArrayList<Assignment> assignments) {
                        txtAssignments.setText(String.valueOf(assignments.size()));

                        new SubmissionRepository().getByClassId(classId, new DataCallback<ArrayList<Submission>>() {
                            @Override
                            public void onSuccess(ArrayList<Submission> subs) {
                                Map<String, Integer> submittedCount = new HashMap<>();
                                for (Submission s : subs) {
                                    Integer c = submittedCount.get(s.getAssignmentId());
                                    submittedCount.put(s.getAssignmentId(), c == null ? 1 : c + 1);
                                }
                                String today = dayFmt.format(new Date());
                                int overdueAssignments = 0, totalMissing = 0;
                                for (Assignment a : assignments) {
                                    if (a.getDueDate() != null && today.compareTo(a.getDueDate()) > 0) {
                                        Integer c = submittedCount.get(a.getId());
                                        int missing = classSize - (c == null ? 0 : c);
                                        if (missing > 0) {
                                            overdueAssignments++;
                                            totalMissing += missing;
                                        }
                                    }
                                }
                                txtOverdue.setText(overdueAssignments + " bài");
                                if (overdueAssignments > 0) {
                                    txtIssues.setText("• Có " + overdueAssignments + " bài tập quá hạn, còn "
                                            + totalMissing + " lượt học viên chưa nộp — cần nhắc nộp.");
                                } else {
                                    txtIssues.setText("Không có bài tập quá hạn chưa nộp. Lớp đang ổn định.");
                                }
                            }

                            @Override
                            public void onFailure(Exception e) {
                                txtOverdue.setText("—");
                            }
                        });
                    }

                    @Override
                    public void onFailure(Exception e) {
                        txtAssignments.setText("—");
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(ClassDashboardActivity.this, "Không tải được dữ liệu: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Phần điểm danh: tỉ lệ đi học của lớp = số bản ghi Có mặt / tổng số bản ghi điểm danh.
     */
    private void loadAttendancePart() {
        new AttendanceRepository().getByClassId(classId, new DataCallback<ArrayList<Attendance>>() {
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
                txtAttendanceRate.setText(Math.round(present * 100f / data.size()) + "%");
            }

            @Override
            public void onFailure(Exception e) {
                txtAttendanceRate.setText("—");
            }
        });
    }
}
