package com.example.trung_tam_tieng_anh.activity;


import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.adapter.GradeAdapter;
import com.example.trung_tam_tieng_anh.model.Grade;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.GradeRepository;
import com.example.trung_tam_tieng_anh.util.Validator;
import com.example.trung_tam_tieng_anh.validation.FormValidator;
import com.example.trung_tam_tieng_anh.validation.RequiredRule;
import com.example.trung_tam_tieng_anh.validation.ScoreRule;

import java.util.ArrayList;

/**
 * Nhập/sửa/xóa nhiều đầu điểm của một học viên trong một lớp (Giáo viên).
 */
public class GradeActivity extends BaseChildActivity {

    TextView txtTitle;
    ListView lvGrade;
    Button btnAddGrade;

    GradeRepository gradeRepository;
    String studentId, studentName, classId, className;
    ArrayList<Grade> grades = new ArrayList<>();

    /**
     * Nhận học viên và lớp qua Intent, hiển thị các đầu điểm; nút Thêm điểm, chạm một đầu điểm để sửa / xóa.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grade);

        gradeRepository = new GradeRepository();
        studentId = getIntent().getStringExtra("studentId");
        studentName = getIntent().getStringExtra("studentName");
        classId = getIntent().getStringExtra("classId");
        className = getIntent().getStringExtra("className");

        txtTitle = findViewById(R.id.txtTitle);
        lvGrade = findViewById(R.id.lvGrade);
        btnAddGrade = findViewById(R.id.btnAddGrade);

        txtTitle.setText("Điểm: " + studentName + "\nLớp: " + className);

        btnAddGrade.setOnClickListener(v -> showGradeDialog(null));
        lvGrade.setOnItemClickListener((parent, view, position, id) ->
                showGradeDialog((Grade) parent.getItemAtPosition(position)));

        loadGrades();
    }

    /**
     * Tải điểm của học viên trong lớp (GradeRepository.getGrades) và hiển thị.
     */
    private void loadGrades() {
        gradeRepository.getGrades(studentId, classId, new DataCallback<ArrayList<Grade>>() {
            @Override
            public void onSuccess(ArrayList<Grade> data) {
                grades = data;
                lvGrade.setAdapter(new GradeAdapter(GradeActivity.this, R.layout.item_grade, grades));
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(GradeActivity.this, "Không tải được điểm: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Hộp thoại thêm (grade == null) hoặc sửa đầu điểm.
     * Kiểm tra: tên cột điểm bắt buộc; điểm bắt buộc, từ 0 đến 10 (ScoreRule).
     * @param grade đầu điểm cần sửa, null nếu thêm mới
     */
    private void showGradeDialog(Grade grade) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_grade, null);
        EditText edtExamName = dialogView.findViewById(R.id.edtExamName);
        EditText edtScore = dialogView.findViewById(R.id.edtScore);
        EditText edtNote = dialogView.findViewById(R.id.edtNote);

        boolean isEdit = grade != null;
        if (isEdit) {
            edtExamName.setText(grade.getExamName());
            edtScore.setText(String.valueOf(grade.getScore()));
            edtNote.setText(grade.getNote());
        }

        FormValidator form = new FormValidator();
        form.add(edtExamName, new RequiredRule("Vui lòng nhập tên cột điểm"));
        form.add(edtScore, new RequiredRule("Vui lòng nhập điểm"), new ScoreRule());

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Sửa điểm" : "Thêm điểm")
                .setView(dialogView)
                .setPositiveButton("Lưu", null)   // tự xử lý bên dưới để dialog không đóng khi dữ liệu sai
                .setNegativeButton("Hủy", null);
        if (isEdit) {
            builder.setNeutralButton("Xóa", (d, which) -> confirmDelete(grade));
        }

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v ->
                form.validateAll(() -> {
                    String examName = edtExamName.getText().toString().trim();
                    double score = Validator.parseScore(edtScore.getText().toString());
                    String note = edtNote.getText().toString().trim();
                    if (isEdit) {
                        grade.setExamName(examName);
                        grade.setScore(score);
                        grade.setNote(note);
                        gradeRepository.updateGrade(grade, reloadCallback("Cập nhật"));
                    } else {
                        gradeRepository.addGrade(new Grade(null, studentId, classId, examName, score, note),
                                reloadCallbackId("Thêm"));
                    }
                    dialog.dismiss();
                })));
        dialog.show();
    }

    /**
     * Hỏi xác nhận trước khi xóa, đồng ý thì gọi repository để xóa.
     * @param grade đầu điểm cần xóa
     */
    private void confirmDelete(Grade grade) {
        new AlertDialog.Builder(this)
                .setTitle("Xác Nhận")
                .setMessage("Xóa điểm \"" + grade.getExamName() + "\"?")
                .setPositiveButton("Xóa", (dialog, which) ->
                        gradeRepository.deleteGrade(grade.getId(), reloadCallback("Xóa")))
                .setNegativeButton("Hủy", null)
                .show();
    }

    /**
     * Tạo callback dùng chung cho thao tác sửa/xóa: thông báo kết quả rồi tải lại danh sách.
     * @param action tên thao tác hiển thị trong thông báo (vd "Xóa")
     * @return callback truyền cho repository
     */
    private DataCallback<Void> reloadCallback(String action) {
        return new DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                Toast.makeText(GradeActivity.this, action + " thành công", Toast.LENGTH_SHORT).show();
                loadGrades();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(GradeActivity.this, action + " thất bại: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        };
    }

    /**
     * Như reload nhưng cho thao tác thêm (repository trả về mã document mới).
     * @param action tên thao tác hiển thị trong thông báo
     * @return callback truyền cho repository
     */
    private DataCallback<String> reloadCallbackId(String action) {
        return new DataCallback<String>() {
            @Override
            public void onSuccess(String id) {
                Toast.makeText(GradeActivity.this, action + " thành công", Toast.LENGTH_SHORT).show();
                loadGrades();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(GradeActivity.this, action + " thất bại: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        };
    }
}
