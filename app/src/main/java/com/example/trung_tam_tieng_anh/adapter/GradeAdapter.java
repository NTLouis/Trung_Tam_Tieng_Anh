package com.example.trung_tam_tieng_anh.adapter;


import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.Grade;

import java.util.ArrayList;

/**
 * Hiển thị các đầu điểm: tên bài kiểm tra, điểm, ghi chú.
 * Dùng chung cho giáo viên (nhập điểm) và học viên (xem bảng điểm).
 * Kế thừa ArrayAdapter và ghi đè getView() để đổ dữ liệu vào layout của từng dòng.
 */
public class GradeAdapter extends ArrayAdapter<Grade> {

    Activity context;
    int resource;
    ArrayList<Grade> gradeList;

    /**
     * @param context Activity chứa ListView (dùng để lấy LayoutInflater)
     * @param resource id layout của một dòng
     * @param gradeList danh sách đầu điểm
     */
    public GradeAdapter(@NonNull Activity context, int resource, @NonNull ArrayList<Grade> gradeList) {
        super(context, resource, gradeList);
        this.context = context;
        this.resource = resource;
        this.gradeList = gradeList;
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

        TextView txtExamName = customView.findViewById(R.id.txtExamName);
        TextView txtScore = customView.findViewById(R.id.txtScore);
        TextView txtNote = customView.findViewById(R.id.txtNote);

        Grade grade = gradeList.get(position);
        txtExamName.setText(grade.getExamName());
        txtScore.setText(String.valueOf(grade.getScore()));
        txtNote.setText(grade.getNote());

        return customView;
    }
}
