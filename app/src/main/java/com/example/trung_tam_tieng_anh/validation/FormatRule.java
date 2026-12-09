package com.example.trung_tam_tieng_anh.validation;

/**
 * Lớp cha trừu tượng cho các quy tắc kiểm tra định dạng.
 *
 * Ô trống được coi là hợp lệ ở đây: việc bắt buộc nhập do RequiredRule đảm nhận.
 * Nhờ vậy cùng một quy tắc dùng được cho cả ô bắt buộc lẫn ô không bắt buộc
 * (ví dụ Số điện thoại: không bắt buộc, nhưng nếu nhập thì phải đúng định dạng).
 *
 * Lớp con chỉ cần cài đặt isValid() (mẫu Template Method).
 */
public abstract class FormatRule implements ValidationRule {

    private final String message;

    /**
     * @param message thông báo lỗi khi sai định dạng
     */
    protected FormatRule(String message) {
        this.message = message;
    }

    /**
     * Khung xử lý cố định (mẫu Template Method): giá trị rỗng coi là hợp lệ (việc bắt buộc nhập
     * do RequiredRule đảm nhận), còn lại hỏi isValid() của lớp con.
     * Khai báo final để lớp con không thay đổi được khung này.
     * @param value giá trị cần kiểm tra
     * @return null nếu hợp lệ, ngược lại là thông báo lỗi
     */
    @Override
    public final String validate(String value) {
        if (value == null || value.isEmpty()) return null;
        return isValid(value) ? null : message;
    }

    /** Giá trị (đã chắc chắn không rỗng) có đúng định dạng không. */
    protected abstract boolean isValid(String value);
}
