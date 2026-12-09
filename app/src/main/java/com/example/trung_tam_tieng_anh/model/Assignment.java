package com.example.trung_tam_tieng_anh.model;


import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/**
 * Bài tập của một lớp (collection "assignments"). Giáo viên tạo, học viên nộp bài.
 */
public class Assignment implements Serializable {

    private String id;
    private String classId;
    private String className;
    private String title;
    private String description;
    private String dueDate;      // hạn nộp, dạng yyyy-MM-dd
    private long createdAt;      // thời điểm tạo (millis)
    private String teacherUid;

    /** Constructor rỗng: bắt buộc để Firestore tự chuyển document thành đối tượng (toObject). */
    public Assignment() {
    }

    /** Constructor đầy đủ tham số, dùng khi tạo bài tập mới trong code. */
    public Assignment(String id, String classId, String className, String title,
                      String description, String dueDate, long createdAt, String teacherUid) {
        this.id = id;
        this.classId = classId;
        this.className = className;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.createdAt = createdAt;
        this.teacherUid = teacherUid;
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

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getTeacherUid() {
        return teacherUid;
    }

    public void setTeacherUid(String teacherUid) {
        this.teacherUid = teacherUid;
    }
}
