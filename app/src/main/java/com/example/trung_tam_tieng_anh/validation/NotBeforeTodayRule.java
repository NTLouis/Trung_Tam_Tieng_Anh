package com.example.trung_tam_tieng_anh.validation;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Ngày dạng yyyy-MM-dd không được trước hôm nay (dùng cho hạn nộp khi tạo bài tập mới). */
public class NotBeforeTodayRule extends FormatRule {

    /**
     * @param message thông báo khi ngày đã qua
     */
    public NotBeforeTodayRule(String message) {
        super(message);
    }

    /**
     * @param value ngày dạng yyyy-MM-dd
     * @return true nếu ngày không trước hôm nay
     */
    @Override
    protected boolean isValid(String value) {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        // Chuỗi yyyy-MM-dd so sánh theo thứ tự chữ cũng chính là thứ tự thời gian
        return value.compareTo(today) >= 0;
    }
}
