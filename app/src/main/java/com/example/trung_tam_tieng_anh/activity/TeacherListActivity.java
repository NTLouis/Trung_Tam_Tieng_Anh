package com.example.trung_tam_tieng_anh.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.adapter.TeacherAdapter;
import com.example.trung_tam_tieng_anh.model.Teacher;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.TeacherRepository;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Danh sách giáo viên (Firestore). Tìm kiếm theo tên/mã trên danh sách đã tải.
 */
public class TeacherListActivity extends AppCompatActivity {

    /**
     * Mở màn hình con (thêm / xem chi tiết) và nhận kết quả trả về.
     * Màn con gọi setResult(RESULT_OK) khi dữ liệu đã thay đổi -> tải lại danh sách.
     * (Thay cho startActivityForResult/onActivityResult đã bị Android đánh dấu lỗi thời.)
     */
    private final ActivityResultLauncher<Intent> childLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadTeachers();
                }
            });

    EditText edtSearch;
    Button btnSearch, btnAddTeacher;
    ListView lvTeacher;

    TeacherRepository teacherRepository;
    ArrayList<Teacher> allTeachers = new ArrayList<>();

    /**
     * Màn danh sách giáo viên: ô tìm kiếm, nút Thêm giáo viên; chạm một giáo viên để xem / sửa chi tiết.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_list);

        teacherRepository = new TeacherRepository();

        edtSearch = findViewById(R.id.edtSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnAddTeacher = findViewById(R.id.btnAddTeacher);
        lvTeacher = findViewById(R.id.lvTeacher);
        lvTeacher.setEmptyView(findViewById(R.id.empty));

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyFilter();
            }
        });

        btnAddTeacher.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                childLauncher.launch(new Intent(TeacherListActivity.this, AddTeacherActivity.class));
            }
        });

        lvTeacher.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Teacher teacher = (Teacher) parent.getItemAtPosition(position);
                Intent i = new Intent(TeacherListActivity.this, TeacherDetailActivity.class);
                i.putExtra("SELECTED_TEACHER", teacher);
                childLauncher.launch(i);
            }
        });

        loadTeachers();
    }

    /**
     * Tải toàn bộ giáo viên (TeacherRepository.getAllTeachers) rồi áp bộ lọc hiện tại.
     */
    private void loadTeachers() {
        teacherRepository.getAllTeachers(new DataCallback<ArrayList<Teacher>>() {
            @Override
            public void onSuccess(ArrayList<Teacher> data) {
                allTeachers = data;
                applyFilter();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(TeacherListActivity.this, "Không tải được danh sách: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Lọc giáo viên theo từ khóa (họ tên hoặc mã giáo viên) trên danh sách đã tải.
     */
    private void applyFilter() {
        String keyword = edtSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        ArrayList<Teacher> result = new ArrayList<>();
        for (Teacher t : allTeachers) {
            if (keyword.isEmpty()
                    || contains(t.getTeacherName(), keyword)
                    || contains(t.getTeacherCode(), keyword)) {
                result.add(t);
            }
        }
        lvTeacher.setAdapter(new TeacherAdapter(this, R.layout.item_teacher, result));
    }

    /**
     * @param value chuỗi được tìm trong (có thể null)
     * @param keywordLower từ khóa đã chuyển chữ thường
     * @return true nếu value chứa từ khóa (không phân biệt hoa thường)
     */
    private boolean contains(String value, String keywordLower) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keywordLower);
    }

}
