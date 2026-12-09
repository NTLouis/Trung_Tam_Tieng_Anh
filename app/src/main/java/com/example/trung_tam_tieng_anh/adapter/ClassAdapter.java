package com.example.trung_tam_tieng_anh.adapter;


import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.ClassRoom;

import java.util.ArrayList;

/**
 * Hiển thị danh sách lớp học: tên lớp, lịch học, khóa học, giáo viên phụ trách.
 * Dùng chung cho màn quản lý lớp của admin và trang chủ giáo viên.
 * Kế thừa ArrayAdapter và ghi đè getView() để đổ dữ liệu vào layout của từng dòng.
 */
public class ClassAdapter extends ArrayAdapter<ClassRoom> {

    Activity context;
    int resource;
    ArrayList<ClassRoom> classList;

    /**
     * @param context Activity chứa ListView (dùng để lấy LayoutInflater)
     * @param resource id layout của một dòng
     * @param classList danh sách lớp
     */
    public ClassAdapter(@NonNull Activity context, int resource, @NonNull ArrayList<ClassRoom> classList) {
        super(context, resource, classList);
        this.context = context;
        this.resource = resource;
        this.classList = classList;
    }

    /**
     * Tạo (hoặc tái sử dụng) view cho dòng thứ position và đổ dữ liệu của phần tử vào.
     * @param position vị trí phần tử trong danh sách
     * @param convertView view cũ có thể tái sử dụng (null nếu chưa có)
     * @param parent ListView chứa dòng
     * @return view của dòng
     */
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        // Tái sử dụng view cũ khi cuộn danh sách (convertView), chỉ inflate layout khi chưa có -> cuộn mượt, đỡ tốn bộ nhớ
        View customView = convertView != null ? convertView
                : this.context.getLayoutInflater().inflate(this.resource, parent, false);

        TextView txtClassName = customView.findViewById(R.id.txtClassName);
        TextView txtSchedule = customView.findViewById(R.id.txtSchedule);
        TextView txtCourseName = customView.findViewById(R.id.txtCourseName);
        TextView txtTeacherName = customView.findViewById(R.id.txtTeacherName);

        ClassRoom c = classList.get(position);
        txtClassName.setText(c.getName());
        txtSchedule.setText(c.getSchedule());
        txtCourseName.setText("Khóa: " + c.getCourseName());
        txtTeacherName.setText("GV: " + c.getTeacherName());

        return customView;
    }
}
