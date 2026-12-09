package com.example.trung_tam_tieng_anh.activity;


import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.adapter.CourseAdapter;
import com.example.trung_tam_tieng_anh.model.Course;
import com.example.trung_tam_tieng_anh.repository.CourseRepository;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.validation.FormValidator;
import com.example.trung_tam_tieng_anh.validation.NotInListRule;
import com.example.trung_tam_tieng_anh.validation.RequiredRule;

import java.util.ArrayList;

/**
 * Quản lý Khóa học (courses): thêm/sửa/xóa qua dialog nhiều trường (tên, trình độ, mô tả).
 */
public class CourseListActivity extends AppCompatActivity {

    ListView lvCourse;
    Button btnAddCourse;

    CourseRepository courseRepository;
    ArrayList<Course> courses = new ArrayList<>();

    String[] arrLevel = {"Beginner", "Intermediate", "Advanced", "IELTS", "TOEIC"};

    /**
     * Màn quản lý khóa học: nút Thêm khóa học; chạm một khóa học để sửa / xóa.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_list);

        courseRepository = new CourseRepository();
        lvCourse = findViewById(R.id.lvCourse);
        lvCourse.setEmptyView(findViewById(R.id.empty));
        btnAddCourse = findViewById(R.id.btnAddCourse);

        btnAddCourse.setOnClickListener(v -> showCourseDialog(null));
        lvCourse.setOnItemClickListener((parent, view, position, id) ->
                showCourseDialog((Course) parent.getItemAtPosition(position)));

        loadCourses();
    }

    /**
     * Tải toàn bộ khóa học (CourseRepository.getAllCourses) và hiển thị.
     */
    private void loadCourses() {
        courseRepository.getAllCourses(new DataCallback<ArrayList<Course>>() {
            @Override
            public void onSuccess(ArrayList<Course> data) {
                courses = data;
                lvCourse.setAdapter(new CourseAdapter(CourseListActivity.this, R.layout.item_course, courses));
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(CourseListActivity.this, "Không tải được danh sách: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /** course == null: thêm mới; ngược lại: sửa (có thêm nút Xóa). */
    private void showCourseDialog(Course course) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_course, null);
        EditText edtName = dialogView.findViewById(R.id.edtCourseName);
        Spinner spnLevel = dialogView.findViewById(R.id.spnLevel);
        EditText edtDescription = dialogView.findViewById(R.id.edtDescription);

        ArrayAdapter<String> levelAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, arrLevel);
        levelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnLevel.setAdapter(levelAdapter);

        boolean isEdit = course != null;
        if (isEdit) {
            edtName.setText(course.getName());
            edtDescription.setText(course.getDescription());
            for (int i = 0; i < arrLevel.length; i++) {
                if (arrLevel[i].equals(course.getLevel())) {
                    spnLevel.setSelection(i);
                    break;
                }
            }
        }

        // Tên bắt buộc và không trùng với khóa học khác (tên của chính khóa đang sửa không tính)
        FormValidator form = new FormValidator();
        form.add(edtName, new RequiredRule("Vui lòng nhập tên khóa học"),
                new NotInListRule(this::courseNames, isEdit ? course.getName() : null, "Tên khóa học đã tồn tại"));

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Sửa khóa học" : "Thêm khóa học")
                .setView(dialogView)
                .setPositiveButton("Lưu", null)   // tự xử lý bên dưới để dialog không đóng khi dữ liệu sai
                .setNegativeButton("Hủy", null);
        if (isEdit) {
            builder.setNeutralButton("Xóa", (d, which) -> confirmDelete(course));
        }

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v ->
                form.validateAll(() -> {
                    String name = edtName.getText().toString().trim();
                    String level = spnLevel.getSelectedItem().toString();
                    String description = edtDescription.getText().toString().trim();
                    if (isEdit) {
                        course.setName(name);
                        course.setLevel(level);
                        course.setDescription(description);
                        courseRepository.updateCourse(course, reloadCallback("Cập nhật"));
                    } else {
                        courseRepository.addCourse(new Course(null, name, level, description),
                                reloadCallbackId("Thêm"));
                    }
                    dialog.dismiss();
                })));
        dialog.show();
    }

    /**
     * @return tên các khóa học hiện có (dùng cho quy tắc không trùng tên)
     */
    private ArrayList<String> courseNames() {
        ArrayList<String> names = new ArrayList<>();
        for (Course c : courses) names.add(c.getName());
        return names;
    }

    /**
     * Hỏi xác nhận trước khi xóa, đồng ý thì gọi repository để xóa.
     * @param course khóa học cần xóa
     */
    private void confirmDelete(Course course) {
        new AlertDialog.Builder(this)
                .setTitle("Xác Nhận")
                .setMessage("Xóa khóa học \"" + course.getName() + "\"?")
                .setPositiveButton("Xóa", (dialog, which) ->
                        courseRepository.deleteCourse(course.getId(), reloadCallback("Xóa")))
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
                Toast.makeText(CourseListActivity.this, action + " thành công", Toast.LENGTH_SHORT).show();
                loadCourses();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(CourseListActivity.this, action + " thất bại: " + e.getMessage(),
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
                Toast.makeText(CourseListActivity.this, action + " thành công", Toast.LENGTH_SHORT).show();
                loadCourses();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(CourseListActivity.this, action + " thất bại: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        };
    }
}
