package com.example.trung_tam_tieng_anh.activity;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Lớp cơ sở cho các màn con: cho nút mũi tên ← trên ActionBar chạy như nút Back
 * (quay lại đúng màn trước còn trong ngăn xếp) thay vì dựng lại màn cha từ đầu.
 *
 * Lý do: cơ chế "Up" mặc định (theo parentActivityName) tạo lại màn cha bằng Intent trống,
 * làm mất dữ liệu truyền qua extras (vd classId/className -> "Lớp: null").
 */
public class BaseChildActivity extends AppCompatActivity {

    /**
     * Nút quay lại trên thanh tiêu đề chỉ đóng màn hình hiện tại (finish) thay vì tạo lại màn cha,
     * nhờ vậy màn cha giữ nguyên dữ liệu đã nhận qua Intent.
     * @return true: đã xử lý sự kiện
     */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
