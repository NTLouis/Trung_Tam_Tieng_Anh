package com.example.trung_tam_tieng_anh.model;


import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/**
 * Hồ sơ học viên (ứng với document trong collection "students" trên Firestore).
 * Gắn với một tài khoản đăng nhập qua "uid". id là document id của Firestore (chuỗi).
 */
public class Student implements Serializable {

    private String id;          // document id trên Firestore (không lưu thành field trong doc)
    private String uid;         // uid tài khoản đăng nhập tương ứng
    private String studentCode;
    private String studentName;
    private String email;       // dùng làm tài khoản đăng nhập
    private String phoneNumber;
    private String level;
    private String className;
    private String classId;     // id lớp học (tham chiếu tới collection "classes")

    /** Constructor rỗng: bắt buộc để Firestore tự chuyển document thành đối tượng (toObject). */
    public Student() {
    }

    /** Constructor đầy đủ tham số, dùng khi tạo học viên mới trong code. */
    public Student(String id, String uid, String studentCode, String studentName,
                   String email, String phoneNumber, String level, String className) {
        this.id = id;
        this.uid = uid;
        this.studentCode = studentCode;
        this.studentName = studentName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.level = level;
        this.className = className;
    }

    // ===== Getter / Setter: truy cập thuộc tính private (đóng gói). =====
    // getId() gắn @Exclude: id là mã document nên không ghi lặp vào nội dung document.

    // id là document id -> KHÔNG lưu lại thành field bên trong document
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

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }
}
