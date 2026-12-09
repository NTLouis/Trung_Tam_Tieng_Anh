package com.example.trung_tam_tieng_anh.adapter;


import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.Teacher;

import java.util.ArrayList;

/**
 * Hiển thị danh sách giáo viên: họ tên, mã giáo viên, ngôn ngữ giảng dạy.
 * Kế thừa ArrayAdapter và ghi đè getView() để đổ dữ liệu vào layout của từng dòng.
 */
public class TeacherAdapter extends ArrayAdapter<Teacher> {

    Activity context;
    int resource;
    ArrayList<Teacher> teacherList;

    /**
     * @param context Activity chứa ListView (dùng để lấy LayoutInflater)
     * @param resource id layout của một dòng
     * @param teacherList danh sách giáo viên
     */
    public TeacherAdapter(@NonNull Activity context, int resource, @NonNull ArrayList<Teacher> teacherList) {
        super(context, resource, teacherList);
        this.context = context;
        this.resource = resource;
        this.teacherList = teacherList;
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

        TextView txtTeacherName = customView.findViewById(R.id.txtTeacherName);
        TextView txtTeacherCode = customView.findViewById(R.id.txtTeacherCode);
        TextView txtLanguage = customView.findViewById(R.id.txtLanguage);

        Teacher teacher = teacherList.get(position);
        txtTeacherName.setText(teacher.getTeacherName());
        txtTeacherCode.setText(teacher.getTeacherCode());
        txtLanguage.setText(teacher.getLanguage());

        return customView;
    }
}
