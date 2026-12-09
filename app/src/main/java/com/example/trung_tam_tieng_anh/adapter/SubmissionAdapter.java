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
import com.example.trung_tam_tieng_anh.model.Submission;

import java.util.ArrayList;

/**
 * Hiển thị mỗi học viên trong lớp kèm trạng thái nộp (Đã nộp / Nộp trễ / Chưa nộp) và nội dung.
 */
public class SubmissionAdapter extends ArrayAdapter<Submission> {

    Activity context;
    int resource;
    ArrayList<Submission> list;

    /**
     * @param context Activity chứa ListView (dùng để lấy LayoutInflater)
     * @param resource id layout của một dòng
     * @param list danh sách bài nộp (kể cả học viên chưa nộp)
     */
    public SubmissionAdapter(@NonNull Activity context, int resource, @NonNull ArrayList<Submission> list) {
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

        TextView txtStudentName = v.findViewById(R.id.txtStudentName);
        TextView txtStatus = v.findViewById(R.id.txtStatus);
        TextView txtContent = v.findViewById(R.id.txtContent);

        Submission s = list.get(position);
        txtStudentName.setText(s.getStudentName());
        txtStatus.setText(Submission.label(s.getStatus()));

        if (Submission.SUBMITTED.equals(s.getStatus())) {
            txtStatus.setTextColor(Color.parseColor("#2E7D32"));
        } else if (Submission.LATE.equals(s.getStatus())) {
            txtStatus.setTextColor(Color.parseColor("#F57F17"));
        } else {
            txtStatus.setTextColor(Color.parseColor("#9E9E9E"));
        }

        String content = s.getContent();
        txtContent.setText(content == null || content.isEmpty() ? "—" : content);

        return v;
    }
}
