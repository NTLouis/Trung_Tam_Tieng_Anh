package com.example.trung_tam_tieng_anh.model;


import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/**
 * Điểm danh: trạng thái của một học viên trong một buổi (date) của một lớp (collection "attendance").
 * Không có thực thể "Buổi học" riêng — buổi học là một date (yyyy-MM-dd).
 */
public class Attendance implements Serializable {

    public static final String PRESENT = "present";   // Có mặt
    public static final String EXCUSED = "excused";    // Vắng có phép
    public static final String ABSENT = "absent";      // Vắng không phép

    private String id;
    private String studentId;
    private String studentName;
    private String classId;
    private String className;
    private String date;      // yyyy-MM-dd
    private String status;    // present | excused | absent

    /** Constructor rỗng: bắt buộc để Firestore tự chuyển document thành đối tượng (toObject). */
    public Attendance() {
    }

    /** Constructor đầy đủ tham số, dùng khi tạo bản ghi điểm danh mới trong code. */
    public Attendance(String id, String studentId, String studentName,
                      String classId, String className, String date, String status) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.classId = classId;
        this.className = className;
        this.date = date;
        this.status = status;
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

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /** Nhãn tiếng Việt của trạng thái, để hiển thị. */
    public static String label(String status) {
        if (EXCUSED.equals(status)) return "Vắng có phép";
        if (ABSENT.equals(status)) return "Vắng không phép";
        return "Có mặt";
    }
}
