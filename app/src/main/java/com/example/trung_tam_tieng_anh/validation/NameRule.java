package com.example.trung_tam_tieng_anh.validation;

/** Họ tên: chỉ chữ cái (kể cả chữ có dấu tiếng Việt) và khoảng trắng, dài 2–50 ký tự. */
public class NameRule extends FormatRule {

    /**
     * Tạo quy tắc với thông báo lỗi mặc định.
     */
    public NameRule() {
        super("Họ tên chỉ gồm chữ cái, dài 2–50 ký tự");
    }

    /**
     * @param value giá trị cần kiểm tra (không rỗng)
     * @return true nếu chỉ gồm chữ cái (kể cả có dấu) và khoảng trắng, dài 2–50 ký tự
     */
    @Override
    protected boolean isValid(String value) {
        // \p{L}: chữ cái mọi ngôn ngữ; \p{M}: dấu kết hợp (khi bộ gõ tách dấu khỏi chữ)
        return value.length() >= 2 && value.length() <= 50 && value.matches("[\\p{L}\\p{M} ]+");
    }
}
