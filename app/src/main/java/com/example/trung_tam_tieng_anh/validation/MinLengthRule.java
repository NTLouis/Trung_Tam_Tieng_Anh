package com.example.trung_tam_tieng_anh.validation;

/** Độ dài tối thiểu (vd mật khẩu tối thiểu 6 ký tự theo giới hạn của Firebase). */
public class MinLengthRule extends FormatRule {

    private final int min;

    /**
     * @param min độ dài tối thiểu
     * @param message thông báo khi ngắn hơn min
     */
    public MinLengthRule(int min, String message) {
        super(message);
        this.min = min;
    }

    /**
     * @param value giá trị cần kiểm tra
     * @return true nếu độ dài ≥ min
     */
    @Override
    protected boolean isValid(String value) {
        return value.length() >= min;
    }
}
