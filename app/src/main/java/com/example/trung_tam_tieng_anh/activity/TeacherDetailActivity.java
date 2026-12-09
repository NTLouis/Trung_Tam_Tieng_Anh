package com.example.trung_tam_tieng_anh.activity;


import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputFilter;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.Subject;
import com.example.trung_tam_tieng_anh.model.Teacher;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.SubjectRepository;
import com.example.trung_tam_tieng_anh.repository.TeacherRepository;
import com.example.trung_tam_tieng_anh.repository.UserRepository;
import com.example.trung_tam_tieng_anh.validation.CodeRule;
import com.example.trung_tam_tieng_anh.validation.FirestoreUniqueRule;
import com.example.trung_tam_tieng_anh.validation.FormValidator;
import com.example.trung_tam_tieng_anh.validation.NameRule;
import com.example.trung_tam_tieng_anh.validation.RequiredRule;

import java.util.ArrayList;

/**
 * Xem / sửa / xóa một giáo viên (Firestore). Ngôn ngữ/môn chọn từ danh mục.
 */
public class TeacherDetailActivity extends BaseChildActivity {

    EditText edtTeacherCode, edtTeacherName, edtEmail;
    Spinner spnLanguage;
    Button btnUpdate, btnDelete;

    TeacherRepository teacherRepository;
    SubjectRepository subjectRepository;
    UserRepository userRepository;
    Teacher teacher;
    ArrayList<String> subjectNames = new ArrayList<>();
    FormValidator form = new FormValidator();

    /**
     * Hiển thị và cho sửa hồ sơ giáo viên nhận qua Intent (mã không trùng, họ tên, ngôn ngữ); có nút Cập nhật và Xóa.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_detail);

        teacherRepository = new TeacherRepository();
        subjectRepository = new SubjectRepository();
        userRepository = new UserRepository();

        edtTeacherCode = findViewById(R.id.edtTeacherCode);
        edtTeacherName = findViewById(R.id.edtTeacherName);
        edtEmail = findViewById(R.id.edtEmail);
        spnLanguage = findViewById(R.id.spnLanguage);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        teacher = (Teacher) getIntent().getSerializableExtra("SELECTED_TEACHER");
        if (teacher == null) {
            Toast.makeText(this, "Không có dữ liệu giáo viên", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        edtTeacherCode.setText(teacher.getTeacherCode());
        edtTeacherName.setText(teacher.getTeacherName());
        edtEmail.setText(teacher.getEmail());

        loadSubjectsAndSelect();

        // Mã hiện tại của chính giáo viên này không tính là trùng
        // Mã luôn viết hoa (hv001 -> HV001) để kiểm tra trùng không bị lọt do khác hoa thường
        edtTeacherCode.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
        form.add(edtTeacherCode, new RequiredRule("Vui lòng nhập mã giáo viên"), new CodeRule())
                .addAsyncRule(new FirestoreUniqueRule("teachers", "teacherCode",
                        teacher.getTeacherCode(), "Mã giáo viên đã tồn tại"));
        form.add(edtTeacherName, new RequiredRule("Vui lòng nhập họ tên"), new NameRule());

        btnUpdate.setOnClickListener(v -> form.validateAll(this::doUpdateTeacher));
        btnDelete.setOnClickListener(v -> new AlertDialog.Builder(v.getContext())
                .setTitle("Xác Nhận")
                .setMessage("Bạn có chắc chắn muốn xóa giáo viên này?")
                .setPositiveButton("Xóa", (dialog, which) -> doDeleteTeacher())
                .setNegativeButton("Hủy", null)
                .show());
    }

    /**
     * Tải danh mục ngôn ngữ vào Spinner và chọn sẵn ngôn ngữ hiện tại của giáo viên.
     */
    private void loadSubjectsAndSelect() {
        subjectRepository.getAllSubjects(new DataCallback<ArrayList<Subject>>() {
            @Override
            public void onSuccess(ArrayList<Subject> data) {
                subjectNames.clear();
                for (Subject s : data) subjectNames.add(s.getName());
                // Giữ lại môn cũ của giáo viên nếu nó không còn trong danh mục
                // (tránh spinner âm thầm đổi giá trị khi cập nhật)
                String current = teacher.getLanguage();
                if (current != null && !current.isEmpty() && !subjectNames.contains(current)) {
                    subjectNames.add(current);
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(TeacherDetailActivity.this,
                        android.R.layout.simple_spinner_item, subjectNames);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spnLanguage.setAdapter(adapter);

                int idx = subjectNames.indexOf(current);
                if (idx >= 0) spnLanguage.setSelection(idx);
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(TeacherDetailActivity.this, "Không tải được danh mục môn: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Cập nhật hồ sơ giáo viên (TeacherRepository.updateTeacher) rồi trả RESULT_OK để danh sách tải lại.
     */
    private void doUpdateTeacher() {
        teacher.setTeacherCode(edtTeacherCode.getText().toString().trim());
        teacher.setTeacherName(edtTeacherName.getText().toString().trim());
        Object selected = spnLanguage.getSelectedItem();
        if (selected != null) {
            teacher.setLanguage(selected.toString());
        }

        btnUpdate.setEnabled(false);
        teacherRepository.updateTeacher(teacher, new DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                Toast.makeText(TeacherDetailActivity.this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }

            @Override
            public void onFailure(Exception e) {
                btnUpdate.setEnabled(true);
                Toast.makeText(TeacherDetailActivity.this, "Cập nhật thất bại: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Hỏi xác nhận rồi xóa hồ sơ giáo viên (teachers) và hồ sơ vai trò của tài khoản (users/{uid}).
     */
    private void doDeleteTeacher() {
        btnDelete.setEnabled(false);
        teacherRepository.deleteTeacher(teacher.getId(), new DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                userRepository.deleteUserDoc(teacher.getUid(), new DataCallback<Void>() {
                    @Override
                    public void onSuccess(Void d) {
                        finishAfterDelete();
                    }

                    @Override
                    public void onFailure(Exception e) {
                        finishAfterDelete();
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                btnDelete.setEnabled(true);
                Toast.makeText(TeacherDetailActivity.this, "Xóa thất bại: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Thông báo đã xóa, trả RESULT_OK để danh sách tải lại và đóng màn hình.
     */
    private void finishAfterDelete() {
        Toast.makeText(this, "Xóa thành công", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }
}
