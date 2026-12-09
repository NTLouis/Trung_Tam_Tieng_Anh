package com.example.trung_tam_tieng_anh.validation;

import com.example.trung_tam_tieng_anh.util.Validator;

/** Email đúng định dạng. */
public class EmailRule extends FormatRule {

    /**
     * Tạo quy tắc với thông báo lỗi mặc định.
     */
    public EmailRule() {
        super("Email không đúng định dạng");
    }

    /**
     * @param value giá trị cần kiểm tra (không rỗng)
     * @return true nếu đúng định dạng email (dùng Validator.isEmail)
     */
    @Override
    protected boolean isValid(String value) {
        return Validator.isEmail(value);
    }
}
