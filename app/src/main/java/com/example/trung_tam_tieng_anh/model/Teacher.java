package com.example.trung_tam_tieng_anh.model;


import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/**
 * Hồ sơ giáo viên (collection "teachers" trên Firestore).
 * Gắn với một tài khoản đăng nhập qua "uid". id là document id của Firestore.
 */
public class Teacher implements Serializable {

    private String id;
    private String uid;
    private String teacherCode;
    private String teacherName;
    private String email;
    private String language;   // ngôn ngữ / môn giảng dạy

    /** Constructor rỗng: bắt buộc để Firestore tự chuyển document thành đối tượng (toObject). */
    public Teacher() {
    }

    /** Constructor đầy đủ tham số, dùng khi tạo giáo viên mới trong code. */
    public Teacher(String id, String uid, String teacherCode, String teacherName,
                   String email, String language) {
        this.id = id;
        this.uid = uid;
        this.teacherCode = teacherCode;
        this.teacherName = teacherName;
        this.email = email;
        this.language = language;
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

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getTeacherCode() {
        return teacherCode;
    }

    public void setTeacherCode(String teacherCode) {
        this.teacherCode = teacherCode;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    // Cho ArrayAdapter hiển thị tên giáo viên trong Spinner
    @Override
    public String toString() {
        return teacherName;
    }
}
