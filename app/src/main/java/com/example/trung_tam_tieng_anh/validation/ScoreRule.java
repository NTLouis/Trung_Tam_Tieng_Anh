package com.example.trung_tam_tieng_anh.validation;

import com.example.trung_tam_tieng_anh.util.Validator;

/** Điểm: số từ 0 đến 10, tối đa 2 chữ số thập phân (chấp nhận cả dấu phẩy, vd 7,25). */
public class ScoreRule extends FormatRule {

    /**
     * Tạo quy tắc với thông báo lỗi mặc định.
     */
    public ScoreRule() {
        super("Điểm phải là số từ 0 đến 10, tối đa 2 chữ số thập phân");
    }

    /**
     * @param value giá trị cần kiểm tra (không rỗng)
     * @return true nếu là điểm trong khoảng 0–10, tối đa 2 chữ số thập phân (dùng Validator.parseScore)
     */
    @Override
    protected boolean isValid(String value) {
        return Validator.parseScore(value) != null;
    }
}
