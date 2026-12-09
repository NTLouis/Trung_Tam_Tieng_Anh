package com.example.trung_tam_tieng_anh.activity;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.adapter.StudentAdapter;
import com.example.trung_tam_tieng_anh.model.Student;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.StudentRepository;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Danh sách học viên (dữ liệu từ Firestore). Tìm kiếm và lọc theo trình độ
 * thực hiện trên danh sách đã tải (client-side).
 */
public class MainActivity extends AppCompatActivity {

    /**
     * Mở màn hình con (thêm / xem chi tiết) và nhận kết quả trả về.
     * Màn con gọi setResult(RESULT_OK) khi dữ liệu đã thay đổi -> tải lại danh sách.
     * (Thay cho startActivityForResult/onActivityResult đã bị Android đánh dấu lỗi thời.)
     */
    private final ActivityResultLauncher<Intent> childLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadStudents();
                }
            });

    Button btnAddStudent, btnSearch;
    EditText edtSearch;
    Spinner spLevel;
    ListView lvStudent;

    String[] arrLevel = {"Tất cả", "Beginner", "Intermediate", "Advanced", "IELTS", "TOEIC"};

    StudentRepository studentRepository;
    ArrayList<Student> allStudents = new ArrayList<>(); // toàn bộ đã tải từ Firestore

    /**
     * Màn danh sách học viên: ô tìm kiếm, lọc theo trình độ, nút Thêm học viên;
     * chạm một học viên để xem / sửa chi tiết.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        studentRepository = new StudentRepository();

        edtSearch = findViewById(R.id.edtSearch);
        btnSearch = findViewById(R.id.btnSearch);
        spLevel = findViewById(R.id.spLevel);
        lvStudent = findViewById(R.id.lvStudent);
        lvStudent.setEmptyView(findViewById(R.id.empty));
        btnAddStudent = findViewById(R.id.btnAddStudent);

        ArrayAdapter<String> adapterLevel = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, arrLevel);
        adapterLevel.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLevel.setAdapter(adapterLevel);
        spLevel.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyFilter();
            }
        });

        btnAddStudent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                childLauncher.launch(new Intent(MainActivity.this, AddStudentActivity.class));
            }
        });

        lvStudent.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Student student = (Student) parent.getItemAtPosition(position);
                Intent i = new Intent(MainActivity.this, StudentDetailActivity.class);
                i.putExtra("SELECTED_STUDENT", student);
                childLauncher.launch(i);
            }
        });

        loadStudents();
    }

    /** Tải toàn bộ học viên từ Firestore rồi hiển thị (áp bộ lọc hiện tại). */
    private void loadStudents() {
        studentRepository.getAllStudents(new DataCallback<ArrayList<Student>>() {
            @Override
            public void onSuccess(ArrayList<Student> data) {
                allStudents = data;
                applyFilter();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(MainActivity.this, "Không tải được danh sách: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /** Lọc theo trình độ (spinner) + từ khóa (ô tìm kiếm) trên danh sách đã tải. */
    private void applyFilter() {
        String keyword = edtSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        String level = spLevel.getSelectedItem() != null ? spLevel.getSelectedItem().toString() : "Tất cả";

        ArrayList<Student> result = new ArrayList<>();
        for (Student s : allStudents) {
            boolean matchLevel = level.equals("Tất cả") || level.equals(s.getLevel());
            boolean matchKeyword = keyword.isEmpty()
                    || contains(s.getStudentName(), keyword)
                    || contains(s.getStudentCode(), keyword)
                    || contains(s.getClassName(), keyword);
            if (matchLevel && matchKeyword) {
                result.add(s);
            }
        }
        lvStudent.setAdapter(new StudentAdapter(this, R.layout.item_student, result));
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
