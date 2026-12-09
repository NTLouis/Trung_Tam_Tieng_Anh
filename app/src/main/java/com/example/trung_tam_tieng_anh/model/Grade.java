package com.example.trung_tam_tieng_anh.model;

import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/**
 * Một đầu điểm của học viên trong một lớp (ứng với document trong collection "grades").
 * Mỗi học viên có thể có nhiều đầu điểm trong cùng lớp (Giữa kỳ, Cuối kỳ, ...).
 */
public class Grade implements Serializable {

    private String id;        // document id trên Firestore (không lưu thành field trong doc)
    private String studentId; // học viên được chấm (tham chiếu students)
    private String classId;   // lớp chấm điểm (tham chiếu classes)
    private String examName;  // tên cột điểm: Giữa kỳ, Cuối kỳ, ...
    private double score;     // điểm số từ 0 đến 10
    private String note;      // ghi chú của giáo viên

    /** Constructor rỗng: bắt buộc để Firestore tự chuyển document thành đối tượng (toObject). */
    public Grade() {
    }

    /** Constructor đầy đủ tham số, dùng khi tạo đầu điểm mới trong code. */
    public Grade(String id, String studentId, String classId, String examName, double score, String note) {
        this.id = id;
        this.studentId = studentId;
        this.classId = classId;
        this.examName = examName;
        this.score = score;
        this.note = note;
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

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
