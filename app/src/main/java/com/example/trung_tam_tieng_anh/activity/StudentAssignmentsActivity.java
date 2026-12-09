package com.example.trung_tam_tieng_anh.activity;


import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.adapter.StudentAssignmentAdapter;
import com.example.trung_tam_tieng_anh.model.Assignment;
import com.example.trung_tam_tieng_anh.model.Submission;
import com.example.trung_tam_tieng_anh.repository.AssignmentRepository;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.SubmissionRepository;
import com.example.trung_tam_tieng_anh.validation.FormValidator;
import com.example.trung_tam_tieng_anh.validation.RequiredRule;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Học viên xem bài tập của lớp mình và nộp bài (text/link).
 */
public class StudentAssignmentsActivity extends BaseChildActivity {

    ListView lvAssignment;

    AssignmentRepository assignmentRepository;
    SubmissionRepository submissionRepository;
    String studentId, studentName, classId;

    final Map<String, Submission> mySubs = new HashMap<>();
    ArrayList<Assignment> assignments = new ArrayList<>();

    private final SimpleDateFormat dayFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private final SimpleDateFormat timeFmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);

    /**
     * Nhận lớp và học viên qua Intent, hiển thị bài tập của lớp kèm trạng thái nộp; chạm một bài để nộp.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_assignments);

        assignmentRepository = new AssignmentRepository();
        submissionRepository = new SubmissionRepository();
        studentId = getIntent().getStringExtra("studentId");
        studentName = getIntent().getStringExtra("studentName");
        classId = getIntent().getStringExtra("classId");

        lvAssignment = findViewById(R.id.lvAssignment);
        lvAssignment.setEmptyView(findViewById(R.id.empty));
        lvAssignment.setOnItemClickListener((parent, view, position, id) ->
                showSubmitDialog((Assignment) parent.getItemAtPosition(position)));

        load();
    }

    /**
     * Tải bài tập của lớp và bài nộp của học viên, ghép theo assignmentId để biết bài nào đã nộp.
     */
    private void load() {
        assignmentRepository.getByClassId(classId, new DataCallback<ArrayList<Assignment>>() {
            @Override
            public void onSuccess(ArrayList<Assignment> data) {
                assignments = data;
                submissionRepository.getByStudentId(studentId, new DataCallback<ArrayList<Submission>>() {
                    @Override
                    public void onSuccess(ArrayList<Submission> subs) {
                        mySubs.clear();
                        for (Submission s : subs) mySubs.put(s.getAssignmentId(), s);
                        lvAssignment.setAdapter(new StudentAssignmentAdapter(
                                StudentAssignmentsActivity.this, R.layout.item_student_assignment, assignments, mySubs));
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(StudentAssignmentsActivity.this, "Không tải được bài nộp: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(StudentAssignmentsActivity.this, "Không tải được bài tập: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Hộp thoại nộp bài (nội dung văn bản hoặc đường link, bắt buộc nhập);
     * đã nộp rồi thì hiện sẵn nội dung cũ để nộp lại.
     * @param a bài tập cần nộp
     */
    private void showSubmitDialog(Assignment a) {
        Submission existing = mySubs.get(a.getId());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_single_input, null);
        TextInputLayout tilInput = dialogView.findViewById(R.id.tilInput);
        EditText edtInput = dialogView.findViewById(R.id.edtInput);
        tilInput.setHint("Nội dung hoặc link bài làm");
        if (existing != null) edtInput.setText(existing.getContent());

        FormValidator form = new FormValidator();
        form.add(edtInput, new RequiredRule("Vui lòng nhập nội dung bài làm"));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(a.getTitle())
                .setMessage("Hạn nộp: " + a.getDueDate() + "\n\n" + a.getDescription())
                .setView(dialogView)
                .setPositiveButton(existing != null ? "Cập nhật" : "Nộp bài", null) // không đóng khi còn trống
                .setNegativeButton("Đóng", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v ->
                form.validateAll(() -> {
                    doSubmit(a, edtInput.getText().toString().trim());
                    dialog.dismiss();
                })));
        dialog.show();
    }

    /**
     * Nộp bài: so ngày hôm nay với hạn nộp để gán trạng thái đúng hạn (SUBMITTED) hay trễ (LATE),
     * rồi ghi qua SubmissionRepository.submit (nộp lại sẽ ghi đè).
     * @param a bài tập
     * @param content nội dung bài làm
     */
    private void doSubmit(Assignment a, String content) {
        String today = dayFmt.format(new Date());
        String status = today.compareTo(a.getDueDate()) > 0 ? Submission.LATE : Submission.SUBMITTED;
        String submittedAt = timeFmt.format(new Date());

        Submission s = new Submission(null, a.getId(), classId, studentId, studentName, content, submittedAt, status);
        submissionRepository.submit(s, new DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                Toast.makeText(StudentAssignmentsActivity.this, "Đã nộp bài", Toast.LENGTH_SHORT).show();
                load();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(StudentAssignmentsActivity.this, "Nộp bài thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
