package com.example.trung_tam_tieng_anh.validation;

import com.example.trung_tam_tieng_anh.util.Validator;

/** Số điện thoại Việt Nam: đúng 10 số, bắt đầu bằng 0. */
public class PhoneRule extends FormatRule {

    /**
     * Tạo quy tắc với thông báo lỗi mặc định.
     */
    public PhoneRule() {
        super("Số điện thoại phải gồm 10 số, bắt đầu bằng 0");
    }

    /**
     * @param value giá trị cần kiểm tra (không rỗng)
     * @return true nếu gồm đúng 10 chữ số và bắt đầu bằng 0
     */
    @Override
    protected boolean isValid(String value) {
        return Validator.isPhone(value);
    }
}
