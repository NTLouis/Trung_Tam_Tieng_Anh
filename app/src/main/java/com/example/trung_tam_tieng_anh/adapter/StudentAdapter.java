package com.example.trung_tam_tieng_anh.adapter;


import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.Student;

import java.util.ArrayList;

/**
 * Hiển thị danh sách học viên: ảnh đại diện, họ tên, mã, trình độ, lớp.
 * Là cầu nối giữa dữ liệu (ArrayList<Student>) và giao diện ListView.
 * Kế thừa ArrayAdapter và ghi đè getView() để đổ dữ liệu vào layout của từng dòng.
 */
public class StudentAdapter extends ArrayAdapter<Student> {

    Activity context;
    int resource;
    ArrayList<Student> studentList;

    /**
     * @param context Activity chứa ListView (dùng để lấy LayoutInflater)
     * @param resource id layout của một dòng
     * @param studentList danh sách học viên
     */
    public StudentAdapter(@NonNull Activity context, int resource, @NonNull ArrayList<Student> studentList)
    {

        super(context, resource, studentList);
        this.context = context;
        this.resource = resource;
        this.studentList = studentList;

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
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent)
    {
        // Tái sử dụng view cũ khi cuộn danh sách (convertView), chỉ inflate layout khi chưa có -> cuộn mượt, đỡ tốn bộ nhớ
        View customView = convertView != null ? convertView
                : this.context.getLayoutInflater().inflate(this.resource, parent, false);

        ImageView imgStudent = customView.findViewById(R.id.imgStudent);

        TextView txtStudentName = customView.findViewById(R.id.txtStudentName);

        TextView txtStudentCode = customView.findViewById(R.id.txtStudentCode);

        TextView txtLevel = customView.findViewById(R.id.txtLevel);

        TextView txtClassName = customView.findViewById(R.id.txtClassName);

        Student student = studentList.get(position);

        txtStudentName.setText(student.getStudentName());

        txtStudentCode.setText(student.getStudentCode());

        txtLevel.setText(student.getLevel());

        txtClassName.setText(student.getClassName());

        return customView;

    }

}