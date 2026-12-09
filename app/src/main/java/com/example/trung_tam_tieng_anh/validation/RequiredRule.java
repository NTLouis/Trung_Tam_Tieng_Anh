package com.example.trung_tam_tieng_anh.validation;

/** Ô bắt buộc nhập. */
public class RequiredRule implements ValidationRule {

    private final String message;

    /**
     * @param message thông báo khi bỏ trống
     */
    public RequiredRule(String message) {
        this.message = message;
    }

    /**
     * @param value giá trị đã bỏ khoảng trắng đầu/cuối
     * @return message nếu rỗng, ngược lại null
     */
    @Override
    public String validate(String value) {
        return value == null || value.isEmpty() ? message : null;
    }
}
