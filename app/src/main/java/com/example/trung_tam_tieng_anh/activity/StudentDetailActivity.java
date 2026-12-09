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
import com.example.trung_tam_tieng_anh.model.ClassRoom;
import com.example.trung_tam_tieng_anh.model.Student;
import com.example.trung_tam_tieng_anh.repository.ClassRepository;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.StudentRepository;
import com.example.trung_tam_tieng_anh.repository.UserRepository;
import com.example.trung_tam_tieng_anh.validation.CodeRule;
import com.example.trung_tam_tieng_anh.validation.FirestoreUniqueRule;
import com.example.trung_tam_tieng_anh.validation.FormValidator;
import com.example.trung_tam_tieng_anh.validation.NameRule;
import com.example.trung_tam_tieng_anh.validation.PhoneRule;
import com.example.trung_tam_tieng_anh.validation.RequiredRule;

import java.util.ArrayList;

/**
 * Xem / sửa / xóa một học viên (Firestore). Lớp học chọn từ danh sách lớp thật.
 * Email chỉ đọc (là tài khoản đăng nhập). Khi xóa: xóa hồ sơ học viên + users/{uid}.
 */
public class StudentDetailActivity extends BaseChildActivity {

    EditText edtStudentCode, edtStudentName, edtEmail, edtPhoneNumber;
    Spinner spnLevel, spnClass;
    Button btnUpdate, btnDelete;

    StudentRepository studentRepository;
    ClassRepository classRepository;
    UserRepository userRepository;
    Student student;
    ArrayList<ClassRoom> classes = new ArrayList<>();
    FormValidator form = new FormValidator();

    String[] arrLevel = {"Beginner", "Intermediate", "Advanced", "IELTS", "TOEIC"};

    /**
     * Hiển thị và cho sửa hồ sơ học viên nhận qua Intent (mã không trùng học viên khác, họ tên, SĐT, trình độ, lớp);
     * có nút Cập nhật và Xóa.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        studentRepository = new StudentRepository();
        classRepository = new ClassRepository();
        userRepository = new UserRepository();

        edtStudentCode = findViewById(R.id.edtStudentCode);
        edtStudentName = findViewById(R.id.edtStudentName);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhoneNumber = findViewById(R.id.edtPhoneNumber);
        spnLevel = findViewById(R.id.spnLevel);
        spnClass = findViewById(R.id.spnClass);
        btnUpdate = findViewById(R.id.btnupdate);
        btnDelete = findViewById(R.id.btndelete);

        ArrayAdapter<String> levelAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, arrLevel);
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnLevel.setAdapter(levelAdapter);

        student = (Student) getIntent().getSerializableExtra("SELECTED_STUDENT");
        if (student == null) {
            Toast.makeText(this, "Không có dữ liệu học viên", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        edtStudentCode.setText(student.getStudentCode());
        edtStudentName.setText(student.getStudentName());
        edtEmail.setText(student.getEmail());
        edtPhoneNumber.setText(student.getPhoneNumber());
        setSpinnerValue(spnLevel, arrLevel, student.getLevel());
        loadClassesAndSelect();

        // Mã hiện tại của chính học viên này không tính là trùng
        // Mã luôn viết hoa (hv001 -> HV001) để kiểm tra trùng không bị lọt do khác hoa thường
        edtStudentCode.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
        form.add(edtStudentCode, new RequiredRule("Vui lòng nhập mã học viên"), new CodeRule())
                .addAsyncRule(new FirestoreUniqueRule("students", "studentCode",
                        student.getStudentCode(), "Mã học viên đã tồn tại"));
        form.add(edtStudentName, new RequiredRule("Vui lòng nhập họ tên"), new NameRule());
        form.add(edtPhoneNumber, new PhoneRule());

        btnUpdate.setOnClickListener(v -> form.validateAll(this::doUpdateStudent));
        btnDelete.setOnClickListener(v -> new AlertDialog.Builder(v.getContext())
                .setTitle("Xác Nhận")
                .setMessage("Bạn có chắc chắn muốn xóa? Hành động này không thể khôi phục.")
                .setPositiveButton("Xóa", (dialog, which) -> doDeleteStudent())
                .setNegativeButton("Hủy", null)
                .show());
    }

    /**
     * Chọn sẵn một giá trị trong Spinner.
     * @param spinner Spinner cần chọn
     * @param data mảng giá trị của Spinner
     * @param value giá trị cần chọn
     */
    private void setSpinnerValue(Spinner spinner, String[] data, String value) {
        for (int i = 0; i < data.length; i++) {
            if (data[i].equals(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    /**
     * Tải danh sách lớp vào Spinner và chọn sẵn lớp hiện tại của học viên.
     */
    private void loadClassesAndSelect() {
        classRepository.getAllClasses(new DataCallback<ArrayList<ClassRoom>>() {
            @Override
            public void onSuccess(ArrayList<ClassRoom> data) {
                classes = data;
                String curId = student.getClassId();
                String curName = student.getClassName();

                // Giữ lại lớp cũ nếu nó không còn trong danh sách (tránh âm thầm đổi lớp khi cập nhật)
                boolean found = false;
                for (ClassRoom c : classes) {
                    if (c.getId() != null && c.getId().equals(curId)) {
                        found = true;
                        break;
                    }
                }
                if (!found && curName != null && !curName.isEmpty()) {
                    classes.add(new ClassRoom(curId, curName, null, null, null, null, null, null));
                }

                ArrayAdapter<ClassRoom> adapter = new ArrayAdapter<>(StudentDetailActivity.this,
                        android.R.layout.simple_spinner_item, classes);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spnClass.setAdapter(adapter);

                for (int i = 0; i < classes.size(); i++) {
                    ClassRoom c = classes.get(i);
                    boolean match = (curId != null && curId.equals(c.getId()))
                            || (curId == null && curName != null && curName.equals(c.getName()));
                    if (match) {
                        spnClass.setSelection(i);
                        break;
                    }
                }
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(StudentDetailActivity.this, "Không tải được danh sách lớp: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Cập nhật hồ sơ học viên (StudentRepository.updateStudent) rồi trả RESULT_OK để danh sách tải lại.
     */
    private void doUpdateStudent() {
        String phone = edtPhoneNumber.getText().toString().trim();
        student.setStudentCode(edtStudentCode.getText().toString().trim());
        student.setStudentName(edtStudentName.getText().toString().trim());
        student.setPhoneNumber(phone);
        student.setLevel(spnLevel.getSelectedItem().toString());
        ClassRoom selectedClass = (ClassRoom) spnClass.getSelectedItem();
        if (selectedClass != null) {
            student.setClassName(selectedClass.getName());
            student.setClassId(selectedClass.getId());
        }
        // email giữ nguyên (là tài khoản đăng nhập)

        btnUpdate.setEnabled(false);
        studentRepository.updateStudent(student, new DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                Toast.makeText(StudentDetailActivity.this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }

            @Override
            public void onFailure(Exception e) {
                btnUpdate.setEnabled(true);
                Toast.makeText(StudentDetailActivity.this, "Cập nhật thất bại: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Hỏi xác nhận rồi xóa hồ sơ học viên (students) và hồ sơ vai trò của tài khoản (users/{uid}).
     */
    private void doDeleteStudent() {
        btnDelete.setEnabled(false);
        studentRepository.deleteStudent(student.getId(), new DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                userRepository.deleteUserDoc(student.getUid(), new DataCallback<Void>() {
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
                Toast.makeText(StudentDetailActivity.this, "Xóa thất bại: " + e.getMessage(),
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
