package com.example.trung_tam_tieng_anh.activity;


import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.adapter.AttendanceAdapter;
import com.example.trung_tam_tieng_anh.model.Attendance;
import com.example.trung_tam_tieng_anh.model.Student;
import com.example.trung_tam_tieng_anh.repository.AttendanceRepository;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.StudentRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

/**
 * Điểm danh cả lớp theo một ngày. Mỗi học viên chọn 1 trong 3 trạng thái.
 * Lưu là "upsert" theo (lớp, ngày, học viên).
 */
public class AttendanceActivity extends BaseChildActivity {

    TextView txtTitle;
    Button btnDate, btnSaveAttendance;
    ListView lvAttendance;

    StudentRepository studentRepository;
    AttendanceRepository attendanceRepository;

    String classId, className, date;
    ArrayList<Student> students = new ArrayList<>();
    ArrayList<String> statuses = new ArrayList<>();

    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    /**
     * Nhận lớp qua Intent, mặc định điểm danh ngày hôm nay; gắn chọn ngày và nút Lưu.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        studentRepository = new StudentRepository();
        attendanceRepository = new AttendanceRepository();
        classId = getIntent().getStringExtra("classId");
        className = getIntent().getStringExtra("className");
        date = sdf.format(Calendar.getInstance().getTime());

        txtTitle = findViewById(R.id.txtTitle);
        btnDate = findViewById(R.id.btnDate);
        lvAttendance = findViewById(R.id.lvAttendance);
        btnSaveAttendance = findViewById(R.id.btnSaveAttendance);

        txtTitle.setText("Điểm danh lớp: " + className);
        btnDate.setText("Ngày: " + date);

        btnDate.setOnClickListener(v -> pickDate());
        btnSaveAttendance.setOnClickListener(v -> saveAll());

        loadData();
    }

    /**
     * Chọn ngày điểm danh bằng DatePicker rồi tải lại dữ liệu của ngày đó.
     */
    private void pickDate() {
        Calendar c = Calendar.getInstance();
        try {
            c.setTime(sdf.parse(date));
        } catch (Exception ignored) {
        }
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, dayOfMonth);
            date = sdf.format(picked.getTime());
            btnDate.setText("Ngày: " + date);
            loadData(); // tải lại trạng thái đã lưu (nếu có) cho ngày mới
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    /**
     * Tải học viên của lớp và các bản ghi điểm danh đã có của ngày đang chọn,
     * ghép lại để mỗi học viên hiện đúng trạng thái đã lưu (chưa có thì mặc định Có mặt).
     */
    private void loadData() {
        studentRepository.getStudentsByClassId(classId, new DataCallback<ArrayList<Student>>() {
            @Override
            public void onSuccess(ArrayList<Student> data) {
                students = data;
                statuses = new ArrayList<>();
                for (int i = 0; i < students.size(); i++) {
                    statuses.add(Attendance.PRESENT); // mặc định Có mặt
                }
                // Nạp trạng thái đã lưu (nếu có) cho ngày hiện tại
                attendanceRepository.getByClassAndDate(classId, date, new DataCallback<ArrayList<Attendance>>() {
                    @Override
                    public void onSuccess(ArrayList<Attendance> saved) {
                        for (Attendance a : saved) {
                            for (int i = 0; i < students.size(); i++) {
                                if (students.get(i).getId().equals(a.getStudentId())) {
                                    statuses.set(i, a.getStatus());
                                    break;
                                }
                            }
                        }
                        lvAttendance.setAdapter(new AttendanceAdapter(AttendanceActivity.this,
                                R.layout.item_attendance, students, statuses));
                    }

                    @Override
                    public void onFailure(Exception e) {
                        // Không có/không tải được trạng thái cũ -> vẫn hiển thị mặc định
                        lvAttendance.setAdapter(new AttendanceAdapter(AttendanceActivity.this,
                                R.layout.item_attendance, students, statuses));
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(AttendanceActivity.this, "Không tải được học viên: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Lưu trạng thái điểm danh của tất cả học viên (AttendanceRepository.saveAttendance cho từng người).
     * Đếm số lần lỗi để báo đúng kết quả: thành công toàn bộ, hoặc thất bại X/Y học viên.
     */
    private void saveAll() {
        if (students.isEmpty()) {
            Toast.makeText(this, "Lớp chưa có học viên", Toast.LENGTH_SHORT).show();
            return;
        }
        btnSaveAttendance.setEnabled(false);
        final int total = students.size();
        final int[] done = {0};
        final int[] failed = {0};
        for (int i = 0; i < total; i++) {
            Student s = students.get(i);
            Attendance a = new Attendance(null, s.getId(), s.getStudentName(),
                    classId, className, date, statuses.get(i));
            attendanceRepository.saveAttendance(a, new DataCallback<Void>() {
                @Override
                public void onSuccess(Void data) {
                    onOneDone();
                }

                @Override
                public void onFailure(Exception e) {
                    failed[0]++;
                    onOneDone();
                }

                private void onOneDone() {
                    done[0]++;
                    if (done[0] == total) {
                        btnSaveAttendance.setEnabled(true);
                        if (failed[0] == 0) {
                            Toast.makeText(AttendanceActivity.this, "Đã lưu điểm danh ngày " + date,
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(AttendanceActivity.this, "Lưu thất bại " + failed[0] + "/" + total
                                    + " học viên. Kiểm tra kết nối mạng và quyền truy cập.", Toast.LENGTH_LONG).show();
                        }
                    }
                }
            });
        }
    }
}
