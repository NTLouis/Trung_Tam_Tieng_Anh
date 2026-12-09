package com.example.trung_tam_tieng_anh.model;

import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/**
 * Danh mục ngôn ngữ / môn giảng dạy (collection "subjects").
 * Dùng làm nguồn cho spinner chọn môn ở form giáo viên.
 */
public class Subject implements Serializable {

    private String id;
    private String name;

    /** Constructor rỗng: bắt buộc để Firestore tự chuyển document thành đối tượng (toObject). */
    public Subject() {
    }

    /** Constructor đầy đủ tham số, dùng khi tạo ngôn ngữ mới trong code. */
    public Subject(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // ===== Getter / Setter: truy cập thuộc tính private (đóng gói). =====
    // getId() gắn @Exclude: id là mã document nên không ghi lặp vào nội dung document.

    @Exclude
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Cho ArrayAdapter hiển thị tên trực tiếp trong ListView/Spinner
    @Override
    public String toString() {
        return name;
    }
}
