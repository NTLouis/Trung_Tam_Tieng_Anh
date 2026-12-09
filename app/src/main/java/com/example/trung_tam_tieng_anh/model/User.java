package com.example.trung_tam_tieng_anh.model;

import java.io.Serializable;

/**
 * Danh tính đăng nhập (ứng với document users/{uid} trên Firestore, uid là mã tài khoản Firebase Auth).
 * Lưu vai trò để điều hướng sau khi đăng nhập và cờ bắt buộc đổi mật khẩu lần đầu.
 */
public class User implements Serializable {

    // Ba vai trò của hệ thống
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_TEACHER = "teacher";
    public static final String ROLE_STUDENT = "student";

    private String uid;
    private String email;
    private String role;                 // "admin" | "teacher" | "student"
    private boolean mustChangePassword;  // true = buộc đổi mật khẩu ở lần đăng nhập đầu

    // Firestore cần constructor rỗng để ánh xạ (toObject)
    public User() {
    }

    /** Constructor đầy đủ tham số, dùng khi tạo tài khoản mới trong code. */
    public User(String uid, String email, String role, boolean mustChangePassword) {
        this.uid = uid;
        this.email = email;
        this.role = role;
        this.mustChangePassword = mustChangePassword;
    }

    // ===== Getter / Setter: truy cập thuộc tính private (đóng gói). =====
    // getId() gắn @Exclude: id là mã document nên không ghi lặp vào nội dung document.

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }
}
