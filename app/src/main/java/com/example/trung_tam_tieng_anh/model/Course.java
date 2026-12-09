package com.example.trung_tam_tieng_anh.model;

import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/**
 * Khóa học chương trình đào tạo theo trình độ.
 * Một Course có thể mở thành nhiều Lớp học (Class tham chiếu courseId).
 */
public class Course implements Serializable {

    private String id;
    private String name;
    private String level;
    private String description;

    /** Constructor rỗng: bắt buộc để Firestore tự chuyển document thành đối tượng (toObject). */
    public Course() {
    }

    /** Constructor đầy đủ tham số, dùng khi tạo khóa học mới trong code. */
    public Course(String id, String name, String level, String description) {
        this.id = id;
        this.name = name;
        this.level = level;
        this.description = description;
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

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Cho ArrayAdapter hiển thị tên khóa trong Spinner
    @Override
    public String toString() {
        return name;
    }
}
