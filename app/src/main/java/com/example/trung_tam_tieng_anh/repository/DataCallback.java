package com.example.trung_tam_tieng_anh.repository;

/**
 * Callback chung cho các thao tác Firestore .
 * Vì đọc/ghi Firebase không trả kết quả ngay, ta truyền callback để nhận kết quả sau.
 */
public interface DataCallback<T> {
    /**
     * Được gọi khi thao tác Firebase thành công.
     * @param data dữ liệu trả về (mã document mới, danh sách, đối tượng, hoặc null)
     */
    void onSuccess(T data);
    /**
     * Được gọi khi thao tác Firebase thất bại (mất mạng, bị Security Rules từ chối, ...).
     * @param e lỗi xảy ra
     */
    void onFailure(Exception e);
}
