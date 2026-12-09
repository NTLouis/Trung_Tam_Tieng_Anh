package com.example.trung_tam_tieng_anh.activity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.adapter.SubmissionAdapter;
import com.example.trung_tam_tieng_anh.model.Student;
import com.example.trung_tam_tieng_anh.model.Submission;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.StudentRepository;
import com.example.trung_tam_tieng_anh.repository.SubmissionRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Giáo viên xem tình hình nộp của một bài tập: từng học viên đã nộp / chưa nộp / trễ + nội dung.
 */
public class SubmissionsActivity extends BaseChildActivity {

    TextView txtTitle, txtCount;
    ListView lvSubmission;

    StudentRepository studentRepository;
    SubmissionRepository submissionRepository;
    String assignmentId, assignmentTitle, classId;

    /**
     * Nhận bài tập và lớp qua Intent, hiển thị tình trạng nộp bài của từng học viên trong lớp.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submissions);

        studentRepository = new StudentRepository();
        submissionRepository = new SubmissionRepository();
        assignmentId = getIntent().getStringExtra("assignmentId");
        assignmentTitle = getIntent().getStringExtra("assignmentTitle");
        classId = getIntent().getStringExtra("classId");

        txtTitle = findViewById(R.id.txtTitle);
        txtCount = findViewById(R.id.txtCount);
        lvSubmission = findViewById(R.id.lvSubmission);
        txtTitle.setText("Bài tập: " + assignmentTitle);

        lvSubmission.setOnItemClickListener((parent, view, position, id) -> {
            Submission s = (Submission) parent.getItemAtPosition(position);
            if (Submission.NONE.equals(s.getStatus())) {
                Toast.makeText(this, "Học viên chưa nộp bài", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle(s.getStudentName() + " · " + Submission.label(s.getStatus()))
                    .setMessage("Thời điểm nộp: " + s.getSubmittedAt() + "\n\nNội dung:\n" + s.getContent())
                    .setPositiveButton("Đóng", null)
                    .show();
        });

        load();
    }

    /**
     * Tải học viên của lớp và bài nộp của bài tập, ghép theo studentId.
     * Học viên chưa nộp được hiển thị với trạng thái NONE (chỉ để hiển thị, không lưu vào CSDL).
     */
    private void load() {
        studentRepository.getStudentsByClassId(classId, new DataCallback<ArrayList<Student>>() {
            @Override
            public void onSuccess(ArrayList<Student> students) {
                submissionRepository.getByAssignmentId(assignmentId, new DataCallback<ArrayList<Submission>>() {
                    @Override
                    public void onSuccess(ArrayList<Submission> subs) {
                        Map<String, Submission> byStudent = new HashMap<>();
                        for (Submission s : subs) byStudent.put(s.getStudentId(), s);

                        ArrayList<Submission> rows = new ArrayList<>();
                        int submitted = 0;
                        for (Student st : students) {
                            Submission s = byStudent.get(st.getId());
                            if (s != null) {
                                rows.add(s);
                                submitted++;
                            } else {
                                rows.add(new Submission(null, assignmentId, classId, st.getId(),
                                        st.getStudentName(), "", "", Submission.NONE));
                            }
                        }
                        txtCount.setText("Đã nộp " + submitted + "/" + students.size());
                        lvSubmission.setAdapter(new SubmissionAdapter(SubmissionsActivity.this, R.layout.item_submission, rows));
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(SubmissionsActivity.this, "Không tải được bài nộp: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(SubmissionsActivity.this, "Không tải được học viên: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
