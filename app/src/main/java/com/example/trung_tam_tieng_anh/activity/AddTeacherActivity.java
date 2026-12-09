package com.example.trung_tam_tieng_anh.activity;


import android.os.Bundle;
import android.text.InputFilter;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.Subject;
import com.example.trung_tam_tieng_anh.model.Teacher;
import com.example.trung_tam_tieng_anh.model.User;
import com.example.trung_tam_tieng_anh.repository.AccountProvisioner;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.SubjectRepository;
import com.example.trung_tam_tieng_anh.repository.TeacherRepository;
import com.example.trung_tam_tieng_anh.validation.CodeRule;
import com.example.trung_tam_tieng_anh.validation.EmailRule;
import com.example.trung_tam_tieng_anh.validation.FieldValidator;
import com.example.trung_tam_tieng_anh.validation.FirestoreUniqueRule;
import com.example.trung_tam_tieng_anh.validation.FormValidator;
import com.example.trung_tam_tieng_anh.validation.NameRule;
import com.example.trung_tam_tieng_anh.validation.RequiredRule;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Thêm giáo viên: lưu hồ sơ + cấp tài khoản. Ngôn ngữ/môn chọn từ danh mục "subjects".
 */
public class AddTeacherActivity extends AppCompatActivity {

    EditText edtTeacherCode, edtTeacherName, edtEmail;
    Spinner spnLanguage;
    Button btnSave, btnReset;

    TeacherRepository teacherRepository;
    SubjectRepository subjectRepository;
    ArrayList<String> subjectNames = new ArrayList<>();

    FormValidator form = new FormValidator();
    FieldValidator emailField;

    /**
     * Khởi tạo màn Thêm giáo viên: ánh xạ view, nạp ngôn ngữ giảng dạy,
     * gắn các quy tắc kiểm tra (mã, họ tên, email) và sự kiện cho nút Lưu / Làm lại.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_teacher);

        edtTeacherCode = findViewById(R.id.edtTeacherCode);
        edtTeacherName = findViewById(R.id.edtTeacherName);
        edtEmail = findViewById(R.id.edtEmail);
        spnLanguage = findViewById(R.id.spnLanguage);
        btnSave = findViewById(R.id.btnSave);
        btnReset = findViewById(R.id.btnReset);

        teacherRepository = new TeacherRepository();
        subjectRepository = new SubjectRepository();

        loadSubjects();

        // Kiểm tra dữ liệu ngay khi rời từng ô
        // Mã luôn viết hoa (hv001 -> HV001) để kiểm tra trùng không bị lọt do khác hoa thường
        edtTeacherCode.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
        form.add(edtTeacherCode, new RequiredRule("Vui lòng nhập mã giáo viên"), new CodeRule())
                .addAsyncRule(new FirestoreUniqueRule("teachers", "teacherCode", null, "Mã giáo viên đã tồn tại"));
        form.add(edtTeacherName, new RequiredRule("Vui lòng nhập họ tên"), new NameRule());
        emailField = form.add(edtEmail, new RequiredRule("Vui lòng nhập email"), new EmailRule())
                .addAsyncRule(new FirestoreUniqueRule("users", "email", null, "Email đã được sử dụng"));

        btnSave.setOnClickListener(v -> form.validateAll(this::doSaveTeacher));
        btnReset.setOnClickListener(v -> doReset());
    }

    /**
     * Nạp danh mục ngôn ngữ (SubjectRepository.getAllSubjects) vào Spinner ngôn ngữ giảng dạy.
     */
    private void loadSubjects() {
        subjectRepository.getAllSubjects(new DataCallback<ArrayList<Subject>>() {
            @Override
            public void onSuccess(ArrayList<Subject> data) {
                subjectNames.clear();
                for (Subject s : data) subjectNames.add(s.getName());
                ArrayAdapter<String> adapter = new ArrayAdapter<>(AddTeacherActivity.this,
                        android.R.layout.simple_spinner_item, subjectNames);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spnLanguage.setAdapter(adapter);
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AddTeacherActivity.this, "Không tải được danh mục môn: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Lưu giáo viên (chỉ được gọi khi form đã hợp lệ):
     * bước 1 cấp tài khoản qua AccountProvisioner.provision(), bước 2 lưu hồ sơ teachers kèm uid.
     * Email đã có tài khoản trên Firebase Auth -> báo lỗi ngay tại ô email.
     */
    private void doSaveTeacher() {
        String teacherCode = edtTeacherCode.getText().toString().trim();
        String teacherName = edtTeacherName.getText().toString().trim();
        // Email lưu chữ thường để so khớp nhất quán (Firebase Auth cũng không phân biệt hoa thường)
        String email = edtEmail.getText().toString().trim().toLowerCase(Locale.ROOT);

        // Guard chống spinner rỗng (chưa có môn nào)
        Object selected = spnLanguage.getSelectedItem();
        if (selected == null) {
            Toast.makeText(this, "Chưa có ngôn ngữ nào. Vào 'Danh sách ngôn ngữ' để thêm trước.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        String language = selected.toString();

        btnSave.setEnabled(false);
        AccountProvisioner.provision(this, email, User.ROLE_TEACHER, new DataCallback<String>() {
            @Override
            public void onSuccess(String uid) {
                Teacher teacher = new Teacher(null, uid, teacherCode, teacherName, email, language);
                teacherRepository.addTeacher(teacher, new DataCallback<String>() {
                    @Override
                    public void onSuccess(String id) {
                        Toast.makeText(AddTeacherActivity.this,
                                "Đã thêm giáo viên và cấp tài khoản (mật khẩu mặc định: "
                                        + AccountProvisioner.DEFAULT_PASSWORD + ")",
                                Toast.LENGTH_LONG).show();
                        setResult(RESULT_OK);
                        finish();
                    }

                    @Override
                    public void onFailure(Exception e) {
                        btnSave.setEnabled(true);
                        Toast.makeText(AddTeacherActivity.this,
                                "Tạo được tài khoản nhưng lưu hồ sơ thất bại: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                btnSave.setEnabled(true);
                if (e instanceof FirebaseAuthUserCollisionException) {
                    emailField.showError("Email đã được sử dụng");
                    emailField.focus();
                } else {
                    Toast.makeText(AddTeacherActivity.this,
                            "Không cấp được tài khoản: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * Xóa trắng form, xóa báo lỗi, đặt lại Spinner và đưa con trỏ về ô mã.
     */
    private void doReset() {
        edtTeacherCode.setText("");
        edtTeacherName.setText("");
        edtEmail.setText("");
        form.clearErrors();
        if (spnLanguage.getAdapter() != null && spnLanguage.getAdapter().getCount() > 0) {
            spnLanguage.setSelection(0);
        }
        edtTeacherCode.requestFocus();
    }
}
