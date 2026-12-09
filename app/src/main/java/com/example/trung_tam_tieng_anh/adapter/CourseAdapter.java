package com.example.trung_tam_tieng_anh.adapter;


import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.Course;

import java.util.ArrayList;

/**
 * Hiển thị danh sách khóa học: tên, trình độ, mô tả.
 * Kế thừa ArrayAdapter và ghi đè getView() để đổ dữ liệu vào layout của từng dòng.
 */
public class CourseAdapter extends ArrayAdapter<Course> {

    Activity context;
    int resource;
    ArrayList<Course> courseList;

    /**
     * @param context Activity chứa ListView (dùng để lấy LayoutInflater)
     * @param resource id layout của một dòng
     * @param courseList danh sách khóa học
     */
    public CourseAdapter(@NonNull Activity context, int resource, @NonNull ArrayList<Course> courseList) {
        super(context, resource, courseList);
        this.context = context;
        this.resource = resource;
        this.courseList = courseList;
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

        TextView txtCourseName = customView.findViewById(R.id.txtCourseName);
        TextView txtLevel = customView.findViewById(R.id.txtLevel);
        TextView txtDescription = customView.findViewById(R.id.txtDescription);

        Course course = courseList.get(position);
        txtCourseName.setText(course.getName());
        txtLevel.setText(course.getLevel());
        txtDescription.setText(course.getDescription());

        return customView;
    }
}
