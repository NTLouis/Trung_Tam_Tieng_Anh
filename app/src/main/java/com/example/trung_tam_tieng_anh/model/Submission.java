package com.example.trung_tam_tieng_anh.model;


import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/**
 * Bài nộp của một học viên cho một bài tập (collection "submissions").
 * content: nội dung text hoặc link (không dùng Firebase Storage).
 */
public class Submission implements Serializable {

    public static final String SUBMITTED = "submitted";  // Đã nộp (đúng hạn)
    public static final String LATE = "late";            // Nộp trễ
    public static final String NONE = "none";            // Chưa nộp (chỉ dùng để hiển thị, không lưu)

    private String id;
    private String assignmentId;
    private String classId;
    private String studentId;
    private String studentName;
    private String content;
    private String submittedAt;   // yyyy-MM-dd HH:mm
    private String status;        // submitted | late

    /** Constructor rỗng: bắt buộc để Firestore tự chuyển document thành đối tượng (toObject). */
    public Submission() {
    }

    /** Constructor đầy đủ tham số, dùng khi tạo bài nộp mới trong code. */
    public Submission(String id, String assignmentId, String classId, String studentId,
                      String studentName, String content, String submittedAt, String status) {
        this.id = id;
        this.assignmentId = assignmentId;
        this.classId = classId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.content = content;
        this.submittedAt = submittedAt;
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

    public String getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(String assignmentId) {
        this.assignmentId = assignmentId;
    }

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(String submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /** Nhãn tiếng Việt của trạng thái nộp. */
    public static String label(String status) {
        if (SUBMITTED.equals(status)) return "Đã nộp";
        if (LATE.equals(status)) return "Nộp trễ";
        return "Chưa nộp";
    }
}
