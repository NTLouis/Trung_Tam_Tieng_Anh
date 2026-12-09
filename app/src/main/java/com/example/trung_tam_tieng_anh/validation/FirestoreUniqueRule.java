package com.example.trung_tam_tieng_anh.validation;

import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Giá trị không được trùng trong một collection Firestore (vd mã học viên, email).
 * Chạy bất đồng bộ nên cài đặt AsyncValidationRule.
 *
 * exceptValue: giá trị hiện tại của chính bản ghi đang sửa, không tính là trùng (null khi thêm mới).
 * Nếu truy vấn lỗi (vd mất mạng) thì không chặn người dùng; khi lưu, Firebase vẫn sẽ báo lỗi nếu có.
 */
public class FirestoreUniqueRule implements AsyncValidationRule {

    private final String collection;
    private final String field;
    private final String exceptValue;
    private final String message;

    /**
     * @param collection collection cần kiểm tra (vd "students")
     * @param field trường không được trùng (vd "studentCode")
     * @param exceptValue giá trị được phép trùng (giá trị cũ khi sửa), null nếu thêm mới
     * @param message thông báo khi bị trùng
     */
    public FirestoreUniqueRule(String collection, String field, String exceptValue, String message) {
        this.collection = collection;
        this.field = field;
        this.exceptValue = exceptValue;
        this.message = message;
    }

    /**
     * Hỏi Firestore xem đã có document nào mang cùng giá trị chưa.
     * Firestore API: collection(collection).whereEqualTo(field, value).limit(1).get().
     * Giá trị rỗng hoặc bằng exceptValue -> hợp lệ; truy vấn lỗi (mất mạng) -> cho qua để không chặn người dùng.
     * @param value giá trị cần kiểm tra
     * @param result nhận null nếu hợp lệ, hoặc thông báo lỗi
     */
    @Override
    public void validate(String value, Result result) {
        if (value == null || value.isEmpty() || value.equals(exceptValue)) {
            result.onResult(null);
            return;
        }
        // Firestore API: truy vấn tối đa 1 document có field == value
        FirebaseFirestore.getInstance()
                .collection(collection)
                .whereEqualTo(field, value)
                .limit(1)
                .get()
                .addOnSuccessListener(query -> result.onResult(query.isEmpty() ? null : message))
                .addOnFailureListener(e -> result.onResult(null));
    }
}
