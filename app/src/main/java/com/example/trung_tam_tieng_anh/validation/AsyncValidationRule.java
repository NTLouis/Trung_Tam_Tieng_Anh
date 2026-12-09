package com.example.trung_tam_tieng_anh.validation;

/**
 * Quy tắc kiểm tra cần chờ kết quả (ví dụ hỏi Firestore xem mã đã tồn tại chưa).
 * Kết quả trả về qua callback vì truy vấn mạng chạy bất đồng bộ.
 */
public interface AsyncValidationRule {

    interface Result {
        /** @param error null nếu hợp lệ, ngược lại là thông báo lỗi */
        void onResult(String error);
    }

    /**
     * Kiểm tra giá trị; kết quả trả về sau qua result (vì phải chờ máy chủ).
     * @param value giá trị cần kiểm tra
     * @param result nhận null nếu hợp lệ, hoặc thông báo lỗi
     */
    void validate(String value, Result result);
}
