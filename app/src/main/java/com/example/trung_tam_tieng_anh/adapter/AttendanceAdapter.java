package com.example.trung_tam_tieng_anh.adapter;


import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.Attendance;
import com.example.trung_tam_tieng_anh.model.Student;

import java.util.ArrayList;

/**
 * Mỗi dòng = 1 học viên + spinner chọn trạng thái (3 mức).
 */
public class AttendanceAdapter extends ArrayAdapter<Student> {

    private final Activity context;
    private final int resource;
    private final ArrayList<Student> students;
    private final ArrayList<String> statuses; // mã trạng thái, song song với students

    private final String[] display = {"Có mặt", "Vắng có phép", "Vắng không phép"};
    private final String[] codes = {Attendance.PRESENT, Attendance.EXCUSED, Attendance.ABSENT};

    /**
     * @param context Activity chứa ListView (dùng để lấy LayoutInflater)
     * @param resource id layout của một dòng
     * @param students học viên của lớp
     * @param statuses trạng thái điểm danh tương ứng từng học viên (được cập nhật khi chọn Spinner)
     */
    public AttendanceAdapter(@NonNull Activity context, int resource,
                             @NonNull ArrayList<Student> students, @NonNull ArrayList<String> statuses) {
        super(context, resource, students);
        this.context = context;
        this.resource = resource;
        this.students = students;
        this.statuses = statuses;
    }

    /**
     * Tạo view cho dòng học viên thứ position: tên + Spinner chọn trạng thái.
     * Luôn tạo view mới, KHÔNG tái sử dụng convertView: mỗi dòng có Spinner kèm listener ghi trạng thái
     * theo vị trí, tái sử dụng view dễ ghi nhầm trạng thái sang học viên khác.
     * @param position vị trí học viên
     * @param convertView không dùng
     * @param parent ListView chứa dòng
     * @return view của dòng
     */
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View customView = context.getLayoutInflater().inflate(this.resource, null);

        TextView txtStudentName = customView.findViewById(R.id.txtStudentName);
        Spinner spnStatus = customView.findViewById(R.id.spnStatus);

        txtStudentName.setText(students.get(position).getStudentName());

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_item, display);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnStatus.setAdapter(statusAdapter);
        spnStatus.setSelection(indexOfCode(statuses.get(position)));

        spnStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                statuses.set(position, codes[pos]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        return customView;
    }

    /**
     * Tìm vị trí của mã trạng thái trong mảng codes.
     * @param code mã trạng thái (present / excused / absent)
     * @return vị trí trong Spinner; không tìm thấy thì 0 (Có mặt)
     */
    private int indexOfCode(String code) {
        for (int i = 0; i < codes.length; i++) {
            if (codes[i].equals(code)) return i;
        }
        return 0; // mặc định "Có mặt"
    }
}
