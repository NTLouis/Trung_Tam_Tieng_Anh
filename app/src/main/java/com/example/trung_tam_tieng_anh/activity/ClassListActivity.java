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
import com.example.trung_tam_tieng_anh.adapter.ClassAdapter;
import com.example.trung_tam_tieng_anh.model.ClassRoom;
import com.example.trung_tam_tieng_anh.model.Course;
import com.example.trung_tam_tieng_anh.model.Teacher;
import com.example.trung_tam_tieng_anh.repository.ClassRepository;
import com.example.trung_tam_tieng_anh.repository.CourseRepository;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.TeacherRepository;
import com.example.trung_tam_tieng_anh.validation.FormValidator;
import com.example.trung_tam_tieng_anh.validation.NotInListRule;
import com.example.trung_tam_tieng_anh.validation.RequiredRule;

import java.util.ArrayList;

/**
 * Quản lý Lớp học: thêm/sửa/xóa qua dialog. Mỗi lớp chọn 1 Khóa học + 1 Giáo viên (spinner nạp từ Firestore).
 */
public class ClassListActivity extends AppCompatActivity {

    ListView lvClass;
    Button btnAddClass;

    ClassRepository classRepository;
    CourseRepository courseRepository;
    TeacherRepository teacherRepository;

    ArrayList<ClassRoom> classes = new ArrayList<>();
    ArrayList<Course> allCourses = new ArrayList<>();
    ArrayList<Teacher> allTeachers = new ArrayList<>();

    /**
     * Màn quản lý lớp học: tải lớp, khóa học, giáo viên; nút Thêm lớp; chạm một lớp để sửa / xóa.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_list);

        classRepository = new ClassRepository();
        courseRepository = new CourseRepository();
        teacherRepository = new TeacherRepository();

        lvClass = findViewById(R.id.lvClass);
        lvClass.setEmptyView(findViewById(R.id.empty));
        btnAddClass = findViewById(R.id.btnAddClass);

        btnAddClass.setOnClickListener(v -> {
            if (allCourses.isEmpty() || allTeachers.isEmpty()) {
                Toast.makeText(this, "Cần có ít nhất 1 khóa học và 1 giáo viên trước khi tạo lớp",
                        Toast.LENGTH_LONG).show();
                return;
            }
            showClassDialog(null);
        });
        lvClass.setOnItemClickListener((parent, view, position, id) ->
                showClassDialog((ClassRoom) parent.getItemAtPosition(position)));

        loadCourses();
        loadTeachers();
        loadClasses();
    }

    /**
     * Tải toàn bộ lớp học (ClassRepository.getAllClasses) và hiển thị.
     */
    private void loadClasses() {
        classRepository.getAllClasses(new DataCallback<ArrayList<ClassRoom>>() {
            @Override
            public void onSuccess(ArrayList<ClassRoom> data) {
                classes = data;
                lvClass.setAdapter(new ClassAdapter(ClassListActivity.this, R.layout.item_class, classes));
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(ClassListActivity.this, "Không tải được lớp: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Tải danh sách khóa học để chọn trong hộp thoại lớp.
     */
    private void loadCourses() {
        courseRepository.getAllCourses(new DataCallback<ArrayList<Course>>() {
            @Override
            public void onSuccess(ArrayList<Course> data) {
                allCourses = data;
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(ClassListActivity.this, "Không tải được khóa học: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Tải danh sách giáo viên để phân công phụ trách lớp.
     */
    private void loadTeachers() {
        teacherRepository.getAllTeachers(new DataCallback<ArrayList<Teacher>>() {
            @Override
            public void onSuccess(ArrayList<Teacher> data) {
                allTeachers = data;
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(ClassListActivity.this, "Không tải được giáo viên: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /** cls == null: thêm mới; ngược lại: sửa (có nút Xóa). */
    private void showClassDialog(ClassRoom cls) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_class, null);
        EditText edtName = dialogView.findViewById(R.id.edtClassName);
        EditText edtSchedule = dialogView.findViewById(R.id.edtSchedule);
        Spinner spnCourse = dialogView.findViewById(R.id.spnCourse);
        Spinner spnTeacher = dialogView.findViewById(R.id.spnTeacher);

        ArrayAdapter<Course> courseAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, allCourses);
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCourse.setAdapter(courseAdapter);

        ArrayAdapter<Teacher> teacherAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, allTeachers);
        teacherAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnTeacher.setAdapter(teacherAdapter);

        boolean isEdit = cls != null;
        if (isEdit) {
            edtName.setText(cls.getName());
            edtSchedule.setText(cls.getSchedule());
            spnCourse.setSelection(indexOfCourse(cls.getCourseId()));
            spnTeacher.setSelection(indexOfTeacher(cls.getTeacherId()));
        }

        // Tên lớp bắt buộc và không trùng với lớp khác (tên của chính lớp đang sửa không tính)
        FormValidator form = new FormValidator();
        form.add(edtName, new RequiredRule("Vui lòng nhập tên lớp"),
                new NotInListRule(this::classNames, isEdit ? cls.getName() : null, "Tên lớp đã tồn tại"));

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Sửa lớp học" : "Thêm lớp học")
                .setView(dialogView)
                .setPositiveButton("Lưu", null)   // tự xử lý bên dưới để dialog không đóng khi dữ liệu sai
                .setNegativeButton("Hủy", null);
        if (isEdit) {
            builder.setNeutralButton("Xóa", (d, which) -> confirmDelete(cls));
        }

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v ->
                form.validateAll(() -> {
                    Course course = (Course) spnCourse.getSelectedItem();
                    Teacher teacher = (Teacher) spnTeacher.getSelectedItem();
                    if (course == null || teacher == null) {
                        Toast.makeText(this, "Thiếu khóa học hoặc giáo viên", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String name = edtName.getText().toString().trim();
                    String schedule = edtSchedule.getText().toString().trim();

                    if (isEdit) {
                        cls.setName(name);
                        cls.setSchedule(schedule);
                        cls.setCourseId(course.getId());
                        cls.setCourseName(course.getName());
                        cls.setTeacherId(teacher.getId());
                        cls.setTeacherName(teacher.getTeacherName());
                        cls.setTeacherUid(teacher.getUid());
                        classRepository.updateClass(cls, reloadCallback("Cập nhật"));
                    } else {
                        ClassRoom newClass = new ClassRoom(null, name, schedule,
                                course.getId(), course.getName(),
                                teacher.getId(), teacher.getTeacherName(), teacher.getUid());
                        classRepository.addClass(newClass, reloadCallbackId("Thêm"));
                    }
                    dialog.dismiss();
                })));
        dialog.show();
    }

    /**
     * @return tên các lớp hiện có (dùng cho quy tắc không trùng tên lớp)
     */
    private ArrayList<String> classNames() {
        ArrayList<String> names = new ArrayList<>();
        for (ClassRoom c : classes) names.add(c.getName());
        return names;
    }

    /**
     * @param courseId mã khóa học
     * @return vị trí khóa học trong Spinner; không tìm thấy thì 0
     */
    private int indexOfCourse(String courseId) {
        for (int i = 0; i < allCourses.size(); i++) {
            if (allCourses.get(i).getId().equals(courseId)) return i;
        }
        return 0;
    }

    /**
     * @param teacherId mã giáo viên
     * @return vị trí giáo viên trong Spinner; không tìm thấy thì 0
     */
    private int indexOfTeacher(String teacherId) {
        for (int i = 0; i < allTeachers.size(); i++) {
            if (allTeachers.get(i).getId().equals(teacherId)) return i;
        }
        return 0;
    }

    /**
     * Hỏi xác nhận trước khi xóa, đồng ý thì gọi repository để xóa.
     * @param cls lớp cần xóa
     */
    private void confirmDelete(ClassRoom cls) {
        new AlertDialog.Builder(this)
                .setTitle("Xác Nhận")
                .setMessage("Xóa lớp \"" + cls.getName() + "\"?")
                .setPositiveButton("Xóa", (dialog, which) ->
                        classRepository.deleteClass(cls.getId(), reloadCallback("Xóa")))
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
                Toast.makeText(ClassListActivity.this, action + " thành công", Toast.LENGTH_SHORT).show();
                loadClasses();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(ClassListActivity.this, action + " thất bại: " + e.getMessage(),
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
                Toast.makeText(ClassListActivity.this, action + " thành công", Toast.LENGTH_SHORT).show();
                loadClasses();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(ClassListActivity.this, action + " thất bại: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        };
    }
}
