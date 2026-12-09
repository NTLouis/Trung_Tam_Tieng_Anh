package com.example.trung_tam_tieng_anh.validation;

/** Mã học viên / giáo viên: chữ cái không dấu và chữ số, không khoảng trắng, tối đa 20 ký tự. */
public class CodeRule extends FormatRule {

    /**
     * Tạo quy tắc với thông báo lỗi mặc định.
     */
    public CodeRule() {
        super("Mã chỉ gồm chữ không dấu và số, không khoảng trắng, tối đa 20 ký tự");
    }

    /**
     * @param value giá trị cần kiểm tra (không rỗng)
     * @return true nếu chỉ gồm chữ không dấu và chữ số, dài 1–20 ký tự
     */
    @Override
    protected boolean isValid(String value) {
        return value.matches("[A-Za-z0-9]{1,20}");
    }
}
