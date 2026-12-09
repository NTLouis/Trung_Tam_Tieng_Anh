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
import com.example.trung_tam_tieng_anh.model.Assignment;
import com.example.trung_tam_tieng_anh.model.Submission;

import java.util.ArrayList;
import java.util.Map;

/**
 * Danh sách bài tập cho học viên, kèm trạng thái nộp của chính học viên đó.
 */
public class StudentAssignmentAdapter extends ArrayAdapter<Assignment> {

    Activity context;
    int resource;
    ArrayList<Assignment> list;
    Map<String, Submission> mySubmissions; // assignmentId -> submission của học viên

    /**
     * @param context Activity chứa ListView (dùng để lấy LayoutInflater)
     * @param resource id layout của một dòng
     * @param list bài tập của lớp
     * @param mySubmissions bài nộp của học viên, khóa là assignmentId
     */
    public StudentAssignmentAdapter(@NonNull Activity context, int resource,
                                    @NonNull ArrayList<Assignment> list,
                                    @NonNull Map<String, Submission> mySubmissions) {
        super(context, resource, list);
        this.context = context;
        this.resource = resource;
        this.list = list;
        this.mySubmissions = mySubmissions;
    }

    /**
     * Tạo (hoặc tái sử dụng) view cho bài tập thứ position: tiêu đề, hạn nộp và trạng thái nộp
     * của chính học viên (xanh: đã nộp, cam: nộp trễ, đỏ: chưa nộp).
     * @param position vị trí bài tập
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
        TextView txtStatus = v.findViewById(R.id.txtStatus);

        Assignment a = list.get(position);
        txtTitle.setText(a.getTitle());
        txtDueDate.setText("Hạn: " + a.getDueDate());

        Submission s = mySubmissions.get(a.getId());
        String status = s != null ? s.getStatus() : Submission.NONE;
        txtStatus.setText(Submission.label(status));
        if (Submission.SUBMITTED.equals(status)) {
            txtStatus.setTextColor(Color.parseColor("#2E7D32"));
        } else if (Submission.LATE.equals(status)) {
            txtStatus.setTextColor(Color.parseColor("#F57F17"));
        } else {
            txtStatus.setTextColor(Color.parseColor("#C62828"));
        }

        return v;
    }
}
