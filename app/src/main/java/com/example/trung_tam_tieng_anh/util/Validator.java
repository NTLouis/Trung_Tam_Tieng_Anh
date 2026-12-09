package com.example.trung_tam_tieng_anh.util;

import android.util.Patterns;

/**
 * Các hàm kiểm tra dữ liệu nhập dùng chung (được các lớp quy tắc trong gói validation gọi tới).
 */
public class Validator {

    /**
     * @param s chuỗi cần kiểm tra
     * @return true nếu đúng định dạng email (theo Patterns.EMAIL_ADDRESS của Android)
     */
    public static boolean isEmail(String s) {
        return s != null && Patterns.EMAIL_ADDRESS.matcher(s).matches();
    }

    /** SĐT di động Việt Nam: đúng 10 chữ số, bắt đầu bằng 0. */
    public static boolean isPhone(String s) {
        return s != null && s.matches("0\\d{9}");
    }

    /**
     * Trả về điểm hợp lệ trong [0, 10], tối đa 2 chữ số thập phân (chấp nhận "7,25" như "7.25"),
     * hoặc null nếu sai định dạng / ngoài khoảng.
     */
    public static Double parseScore(String s) {
        if (s == null) return null;
        String normalized = s.trim().replace(',', '.');
        if (!normalized.matches("\\d{1,2}(\\.\\d{1,2})?")) return null;
        double v = Double.parseDouble(normalized);
        return v <= 10 ? v : null;
    }
}
