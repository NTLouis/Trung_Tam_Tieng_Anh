package com.example.trung_tam_tieng_anh.validation;

import android.widget.EditText;

/** Giá trị phải trùng với một ô khác (vd ô Xác nhận mật khẩu phải khớp ô Mật khẩu mới). */
public class MatchRule extends FormatRule {

    private final EditText other;

    /**
     * @param other ô mà giá trị phải trùng khớp (vd ô Mật khẩu mới)
     * @param message thông báo khi không khớp
     */
    public MatchRule(EditText other, String message) {
        super(message);
        this.other = other;
    }

    /**
     * @param value giá trị cần kiểm tra
     * @return true nếu trùng với nội dung hiện tại của ô other
     */
    @Override
    protected boolean isValid(String value) {
        return value.equals(other.getText().toString().trim());
    }
}
