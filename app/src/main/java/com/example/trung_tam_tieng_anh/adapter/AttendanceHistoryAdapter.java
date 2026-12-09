package com.example.trung_tam_tieng_anh.adapter;


import android.app.Activity;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.Attendance;

import java.util.ArrayList;

/**
 * Hiển thị lịch sử điểm danh của học viên: ngày + lớp + trạng thái.
 */
public class AttendanceHistoryAdapter extends ArrayAdapter<Attendance> {

    Activity context;
    int resource;
    ArrayList<Attendance> list;

    /**
     * @param context Activity chứa ListView (dùng để lấy LayoutInflater)
     * @param resource id layout của một dòng
     * @param list danh sách bản ghi điểm danh
     */
    public AttendanceHistoryAdapter(@NonNull Activity context, int resource, @NonNull ArrayList<Attendance> list) {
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
        View customView = convertView != null ? convertView
                : context.getLayoutInflater().inflate(this.resource, parent, false);

        TextView txtDate = customView.findViewById(R.id.txtDate);
        TextView txtClassName = customView.findViewById(R.id.txtClassName);
        TextView txtStatus = customView.findViewById(R.id.txtStatus);

        Attendance a = list.get(position);
        txtDate.setText(a.getDate());
        txtClassName.setText(a.getClassName());
        txtStatus.setText(Attendance.label(a.getStatus()));

        if (Attendance.PRESENT.equals(a.getStatus())) {
            txtStatus.setTextColor(Color.parseColor("#2E7D32"));   // xanh lá
        } else if (Attendance.EXCUSED.equals(a.getStatus())) {
            txtStatus.setTextColor(Color.parseColor("#F9A825"));   // vàng
        } else {
            txtStatus.setTextColor(Color.parseColor("#C62828"));   // đỏ
        }

        return customView;
    }
}
