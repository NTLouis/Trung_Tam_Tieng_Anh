package com.example.trung_tam_tieng_anh.adapter;


import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.Assignment;

import java.util.ArrayList;

/**
 * Hiển thị danh sách bài tập của lớp cho giáo viên: tiêu đề, hạn nộp, mô tả.
 * Kế thừa ArrayAdapter và ghi đè getView() để đổ dữ liệu vào layout của từng dòng.
 */
public class AssignmentAdapter extends ArrayAdapter<Assignment> {

    Activity context;
    int resource;
    ArrayList<Assignment> list;

    /**
     * @param context Activity chứa ListView (dùng để lấy LayoutInflater)
     * @param resource id layout của một dòng
     * @param list danh sách bài tập
     */
    public AssignmentAdapter(@NonNull Activity context, int resource, @NonNull ArrayList<Assignment> list) {
        super(context, resource, list);
        this.context = context;
        this.resource = resource;
        this.list = list;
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
        View v = convertView != null ? convertView
                : context.getLayoutInflater().inflate(this.resource, parent, false);

        TextView txtTitle = v.findViewById(R.id.txtTitle);
        TextView txtDueDate = v.findViewById(R.id.txtDueDate);
        TextView txtDescription = v.findViewById(R.id.txtDescription);

        Assignment a = list.get(position);
        txtTitle.setText(a.getTitle());
        txtDueDate.setText("Hạn: " + a.getDueDate());
        txtDescription.setText(a.getDescription());

        return v;
    }
}
