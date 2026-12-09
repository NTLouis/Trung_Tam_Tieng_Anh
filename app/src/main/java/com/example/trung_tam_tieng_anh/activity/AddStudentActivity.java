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
import com.example.trung_tam_tieng_anh.model.ClassRoom;
import com.example.trung_tam_tieng_anh.model.Student;
import com.example.trung_tam_tieng_anh.model.User;
import com.example.trung_tam_tieng_anh.repository.AccountProvisioner;
import com.example.trung_tam_tieng_anh.repository.ClassRepository;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.StudentRepository;
import com.example.trung_tam_tieng_anh.validation.CodeRule;
import com.example.trung_tam_tieng_anh.validation.EmailRule;
import com.example.trung_tam_tieng_anh.validation.FieldValidator;
import com.example.trung_tam_tieng_anh.validation.FirestoreUniqueRule;
import com.example.trung_tam_tieng_anh.validation.FormValidator;
import com.example.trung_tam_tieng_anh.validation.NameRule;
import com.example.trung_tam_tieng_anh.validation.PhoneRule;
import com.example.trung_tam_tieng_anh.validation.RequiredRule;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Thêm học viên: lưu hồ sơ + cấp tài khoản. Lớp học chọn từ danh sách lớp thật (Firestore).
 */
public class AddStudentActivity extends AppCompatActivity {

    EditText edtStudentCode, edtStudentName, edtEmail, edtPhoneNumber;
    Spinner spnLevel, spnClass;
    Button btnSave, btnReset;

    StudentRepository studentRepository;
    ClassRepository classRepository;
    ArrayList<ClassRoom> classes = new ArrayList<>();

    FormValidator form = new FormValidator();
    FieldValidator emailField;

    String[] arrLevel = {"Beginner", "Intermediate", "Advanced", "IELTS", "TOEIC"};

    /**
     * Khởi tạo màn Thêm học viên: ánh xạ view, nạp trình độ và lớp học,
     * gắn các quy tắc kiểm tra cho từng ô (mã, họ tên, email, SĐT) và sự kiện cho nút Lưu / Làm lại.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        edtStudentCode = findViewById(R.id.edtStudentCode);
        edtStudentName = findViewById(R.id.edtStudentName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhoneNumber = findViewById(R.id.edtPhoneNumber);
        spnLevel = findViewById(R.id.spnLevel);
        spnClass = findViewById(R.id.spnClass);
        btnSave = findViewById(R.id.btnSave);
        btnReset = findViewById(R.id.btnReset);

        studentRepository = new StudentRepository();
        classRepository = new ClassRepository();

        // Trình độ: danh sách cố định
        ArrayAdapter<String> levelAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, arrLevel);
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnLevel.setAdapter(levelAdapter);

        // Lớp học: nạp từ Firestore
        loadClasses();

        // Kiểm tra dữ liệu ngay khi rời từng ô
        // Mã luôn viết hoa (hv001 -> HV001) để kiểm tra trùng không bị lọt do khác hoa thường
        edtStudentCode.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
        form.add(edtStudentCode, new RequiredRule("Vui lòng nhập mã học viên"), new CodeRule())
                .addAsyncRule(new FirestoreUniqueRule("students", "studentCode", null, "Mã học viên đã tồn tại"));
        form.add(edtStudentName, new RequiredRule("Vui lòng nhập họ tên"), new NameRule());
        emailField = form.add(edtEmail, new RequiredRule("Vui lòng nhập email"), new EmailRule())
                .addAsyncRule(new FirestoreUniqueRule("users", "email", null, "Email đã được sử dụng"));
        form.add(edtPhoneNumber, new PhoneRule());

        btnSave.setOnClickListener(v -> form.validateAll(this::doSaveStudent));
        btnReset.setOnClickListener(v -> doReset());
    }

    /**
     * Nạp danh sách lớp học (ClassRepository.getAllClasses) vào Spinner lớp.
     */
    private void loadClasses() {
        classRepository.getAllClasses(new DataCallback<ArrayList<ClassRoom>>() {
            @Override
            public void onSuccess(ArrayList<ClassRoom> data) {
                classes = data;
                ArrayAdapter<ClassRoom> adapter = new ArrayAdapter<>(AddStudentActivity.this,
                        android.R.layout.simple_spinner_item, classes);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spnClass.setAdapter(adapter);
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AddStudentActivity.this, "Không tải được danh sách lớp: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Lưu học viên (chỉ được gọi khi form đã hợp lệ):
     * bước 1 cấp tài khoản qua AccountProvisioner.provision(), bước 2 lưu hồ sơ students kèm uid và lớp.
     * Email đã có tài khoản trên Firebase Auth -> báo lỗi ngay tại ô email.
     */
    private void doSaveStudent() {
        String studentCode = edtStudentCode.getText().toString().trim();
        String studentName = edtStudentName.getText().toString().trim();
        // Email lưu chữ thường để so khớp nhất quán (Firebase Auth cũng không phân biệt hoa thường)
        String email = edtEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String phoneNumber = edtPhoneNumber.getText().toString().trim();
        String level = spnLevel.getSelectedItem().toString();

        // Guard chống spinner lớp rỗng (chưa có lớp nào)
        ClassRoom selectedClass = (ClassRoom) spnClass.getSelectedItem();
        if (selectedClass == null) {
            Toast.makeText(this, "Chưa có lớp nào. Vào 'Quản lý lớp học' tạo lớp trước.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        String className = selectedClass.getName();
        String classId = selectedClass.getId();

        btnSave.setEnabled(false);

        // Bước 1: cấp tài khoản (app phụ) + tạo hồ sơ vai trò users/{uid}
        AccountProvisioner.provision(this, email, User.ROLE_STUDENT, new DataCallback<String>() {
            @Override
            public void onSuccess(String uid) {
                // Bước 2: lưu hồ sơ học viên (gắn uid + lớp)
                Student student = new Student(null, uid, studentCode, studentName,
                        email, phoneNumber, level, className);
                student.setClassId(classId);
                studentRepository.addStudent(student, new DataCallback<String>() {
                    @Override
                    public void onSuccess(String id) {
                        Toast.makeText(AddStudentActivity.this,
                                "Đã thêm học viên và cấp tài khoản (mật khẩu mặc định: "
                                        + AccountProvisioner.DEFAULT_PASSWORD + ")",
                                Toast.LENGTH_LONG).show();
                        setResult(RESULT_OK);
                        finish();
                    }

                    @Override
                    public void onFailure(Exception e) {
                        btnSave.setEnabled(true);
                        Toast.makeText(AddStudentActivity.this,
                                "Tạo được tài khoản nhưng lưu hồ sơ thất bại: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                btnSave.setEnabled(true);
                if (e instanceof FirebaseAuthUserCollisionException) {
                    // Email đã có tài khoản Auth (kể cả tài khoản cũ đã bị xóa hồ sơ)
                    emailField.showError("Email đã được sử dụng");
                    emailField.focus();
                } else {
                    Toast.makeText(AddStudentActivity.this,
                            "Không cấp được tài khoản: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * Xóa trắng form, xóa báo lỗi, đặt lại các Spinner và đưa con trỏ về ô mã.
     */
    private void doReset() {
        edtStudentCode.setText("");
        edtStudentName.setText("");
        edtEmail.setText("");
        edtPhoneNumber.setText("");
        form.clearErrors();
        spnLevel.setSelection(0);
        if (spnClass.getAdapter() != null && spnClass.getAdapter().getCount() > 0) {
            spnClass.setSelection(0);
        }
        edtStudentCode.requestFocus();
    }
}
