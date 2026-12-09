package com.example.trung_tam_tieng_anh.validation;

/**
 * Một quy tắc kiểm tra dữ liệu của một ô nhập (kiểm tra ngay, không cần mạng).
 * Mỗi lớp quy tắc cụ thể cài đặt interface này theo cách riêng (đa hình).
 */
public interface ValidationRule {

    /**
     * @param value giá trị trong ô (đã bỏ khoảng trắng hai đầu)
     * @return null nếu hợp lệ, ngược lại là thông báo lỗi hiển thị dưới ô
     */
    String validate(String value);
}
