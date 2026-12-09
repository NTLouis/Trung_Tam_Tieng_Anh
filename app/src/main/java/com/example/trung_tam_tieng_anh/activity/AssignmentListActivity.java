package com.example.trung_tam_tieng_anh.activity;


import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.adapter.AssignmentAdapter;
import com.example.trung_tam_tieng_anh.model.Assignment;
import com.example.trung_tam_tieng_anh.repository.AssignmentRepository;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.validation.FieldValidator;
import com.example.trung_tam_tieng_anh.validation.FormValidator;
import com.example.trung_tam_tieng_anh.validation.NotBeforeTodayRule;
import com.example.trung_tam_tieng_anh.validation.RequiredRule;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

/**
 * Giáo viên quản lý bài tập của một lớp: thêm/sửa/xóa; chạm để xem bài nộp.
 */
public class AssignmentListActivity extends BaseChildActivity {

    ListView lvAssignment;
    Button btnAdd;

    AssignmentRepository assignmentRepository;
    String classId, className;

    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    /**
     * Nhận lớp (classId, className) qua Intent và hiển thị bài tập của lớp.
     * Nút Thêm: giao bài mới; chạm một bài: xem danh sách bài nộp; chạm giữ: sửa / xóa.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assignment_list);

        assignmentRepository = new AssignmentRepository();
        classId = getIntent().getStringExtra("classId");
        className = getIntent().getStringExtra("className");

        TextView txtTitle = findViewById(R.id.txtTitle);
        txtTitle.setText("Bài tập - " + className);

        lvAssignment = findViewById(R.id.lvAssignment);
        lvAssignment.setEmptyView(findViewById(R.id.empty));
        btnAdd = findViewById(R.id.btnAddAssignment);

        btnAdd.setOnClickListener(v -> showDialog(null));

        lvAssignment.setOnItemClickListener((parent, view, position, id) -> {
            Assignment a = (Assignment) parent.getItemAtPosition(position);
            Intent i = new Intent(this, SubmissionsActivity.class);
            i.putExtra("assignmentId", a.getId());
            i.putExtra("assignmentTitle", a.getTitle());
            i.putExtra("classId", classId);
            startActivity(i);
        });

        lvAssignment.setOnItemLongClickListener((parent, view, position, id) -> {
            showDialog((Assignment) parent.getItemAtPosition(position));
            return true;
        });

        loadAssignments();
    }

    /**
     * Tải bài tập của lớp (AssignmentRepository.getByClassId) và hiển thị.
     */
    private void loadAssignments() {
        assignmentRepository.getByClassId(classId, new DataCallback<ArrayList<Assignment>>() {
            @Override
            public void onSuccess(ArrayList<Assignment> data) {
                lvAssignment.setAdapter(new AssignmentAdapter(AssignmentListActivity.this, R.layout.item_assignment, data));
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AssignmentListActivity.this, "Không tải được bài tập: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Hộp thoại thêm (existing == null) hoặc sửa bài tập.
     * Kiểm tra: tên bắt buộc; hạn nộp không trước hôm nay (bài cũ được giữ nguyên ngày cũ).
     * Nút Lưu được gắn lại sự kiện để hộp thoại không tự đóng khi dữ liệu sai.
     * @param existing bài tập cần sửa, null nếu thêm mới
     */
    private void showDialog(Assignment existing) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_assignment, null);
        EditText edtTitle = dialogView.findViewById(R.id.edtTitle);
        EditText edtDescription = dialogView.findViewById(R.id.edtDescription);
        EditText edtDueDate = dialogView.findViewById(R.id.edtDueDate);

        boolean isEdit = existing != null;
        if (isEdit) {
            edtTitle.setText(existing.getTitle());
            edtDescription.setText(existing.getDescription());
            edtDueDate.setText(existing.getDueDate());
        } else {
            Calendar c = Calendar.getInstance();
            c.add(Calendar.DAY_OF_MONTH, 7);
            edtDueDate.setText(sdf.format(c.getTime()));
        }
        FormValidator form = new FormValidator();
        form.add(edtTitle, new RequiredRule("Vui lòng nhập tên bài tập"));
        // Bài mới: hạn nộp không được trước hôm nay. Bài cũ: vẫn cho giữ nguyên ngày cũ.
        NotBeforeTodayRule notBeforeToday = new NotBeforeTodayRule("Hạn nộp không được trước hôm nay");
        String originalDue = isEdit ? existing.getDueDate() : null;
        FieldValidator dueField = form.add(edtDueDate,
                value -> value.equals(originalDue) ? null : notBeforeToday.validate(value));
        // Ô ngày chọn bằng lịch (không gõ tay) nên kiểm tra ngay sau khi chọn
        edtDueDate.setOnClickListener(v -> pickDate(edtDueDate, dueField::validateNow));

        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Sửa bài tập" : "Thêm bài tập")
                .setView(dialogView)
                .setPositiveButton("Lưu", null)   // tự xử lý bên dưới để dialog không đóng khi dữ liệu sai
                .setNegativeButton("Hủy", null);
        if (isEdit) {
            b.setNeutralButton("Xóa", (d, which) -> confirmDelete(existing));
        }

        AlertDialog dialog = b.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v ->
                form.validateAll(() -> {
                    String title = edtTitle.getText().toString().trim();
                    String desc = edtDescription.getText().toString().trim();
                    String due = edtDueDate.getText().toString().trim();
                    if (isEdit) {
                        existing.setTitle(title);
                        existing.setDescription(desc);
                        existing.setDueDate(due);
                        assignmentRepository.updateAssignment(existing, reload("Cập nhật"));
                    } else {
                        // Firebase Auth API: uid giáo viên đang đăng nhập, lưu vào bài tập (teacherUid)
                        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
                        Assignment a = new Assignment(null, classId, className, title, desc, due,
                                System.currentTimeMillis(), uid);
                        assignmentRepository.addAssignment(a, reloadId("Thêm"));
                    }
                    dialog.dismiss();
                })));
        dialog.show();
    }

    /**
     * Mở DatePicker và ghi ngày đã chọn (yyyy-MM-dd) vào ô target.
     * @param target ô nhận ngày
     * @param onPicked chạy sau khi chọn (để kiểm tra lại ô ngay)
     */
    private void pickDate(EditText target, Runnable onPicked) {
        Calendar c = Calendar.getInstance();
        try {
            c.setTime(sdf.parse(target.getText().toString()));
        } catch (Exception ignored) {
        }
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, day);
            target.setText(sdf.format(picked.getTime()));
            onPicked.run();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    /**
     * Hỏi xác nhận trước khi xóa, đồng ý thì gọi repository để xóa.
     * @param a bài tập cần xóa
     */
    private void confirmDelete(Assignment a) {
        new AlertDialog.Builder(this)
                .setTitle("Xác Nhận")
                .setMessage("Xóa bài tập \"" + a.getTitle() + "\"?")
                .setPositiveButton("Xóa", (dialog, which) -> assignmentRepository.deleteAssignment(a.getId(), reload("Xóa")))
                .setNegativeButton("Hủy", null)
                .show();
    }

    /**
     * Tạo callback dùng chung cho thao tác sửa/xóa: thông báo kết quả rồi tải lại danh sách.
     * @param action tên thao tác hiển thị trong thông báo (vd "Xóa")
     * @return callback truyền cho repository
     */
    private DataCallback<Void> reload(String action) {
        return new DataCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                Toast.makeText(AssignmentListActivity.this, action + " thành công", Toast.LENGTH_SHORT).show();
                loadAssignments();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AssignmentListActivity.this, action + " thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
    }

    /**
     * Như reload nhưng cho thao tác thêm (repository trả về mã document mới).
     * @param action tên thao tác hiển thị trong thông báo
     * @return callback truyền cho repository
     */
    private DataCallback<String> reloadId(String action) {
        return new DataCallback<String>() {
            @Override
            public void onSuccess(String id) {
                Toast.makeText(AssignmentListActivity.this, action + " thành công", Toast.LENGTH_SHORT).show();
                loadAssignments();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AssignmentListActivity.this, action + " thất bại: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
    }
}
