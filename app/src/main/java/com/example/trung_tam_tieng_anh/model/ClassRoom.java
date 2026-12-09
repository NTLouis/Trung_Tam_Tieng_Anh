package com.example.trung_tam_tieng_anh.model;

import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

/**
 * Lớp học
 * Tham chiếu Khóa học (courseId) và Giáo viên phụ trách (teacherId).
 * Lưu kèm courseName/teacherName (denormalized) để hiển thị nhanh khỏi phải tra cứu;
 * lưu teacherUid để (giáo viên xem lớp mình) lọc trực tiếp theo tài khoản đăng nhập.
 */
public class ClassRoom implements Serializable {

    private String id;
    private String name;
    private String schedule;
    private String courseId;
    private String courseName;
    private String teacherId;
    private String teacherName;
    private String teacherUid;

    /** Constructor rỗng: bắt buộc để Firestore tự chuyển document thành đối tượng (toObject). */
    public ClassRoom() {
    }

    /** Constructor đầy đủ tham số, dùng khi tạo lớp học mới trong code. */
    public ClassRoom(String id, String name, String schedule,
                     String courseId, String courseName,
                     String teacherId, String teacherName, String teacherUid) {
        this.id = id;
        this.name = name;
        this.schedule = schedule;
        this.courseId = courseId;
        this.courseName = courseName;
        this.teacherId = teacherId;
        this.teacherName = teacherName;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSchedule() {
        return schedule;
    }

    public void setSchedule(String schedule) {
        this.schedule = schedule;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public String getTeacherUid() {
        return teacherUid;
    }

    public void setTeacherUid(String teacherUid) {
        this.teacherUid = teacherUid;
    }

    // Cho ArrayAdapter hiển thị tên lớp trong Spinner
    @Override
    public String toString() {
        return name;
    }
}
