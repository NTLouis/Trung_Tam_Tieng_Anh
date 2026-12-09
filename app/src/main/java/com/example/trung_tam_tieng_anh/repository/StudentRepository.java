package com.example.trung_tam_tieng_anh.repository;

import androidx.annotation.NonNull;

import com.example.trung_tam_tieng_anh.model.Student;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

/**
 * Truy cập collection "students" trên Firestore (thay cho DatabaseHelper/SQLite).
 * Tìm kiếm và lọc theo trình độ được xử lý phía client (trên danh sách đã tải)
 * vì Firestore không hỗ trợ tìm chuỗi con (LIKE %..%) trực tiếp.
 */
public class StudentRepository {

    public static final String COLLECTION = "students";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Thêm mới một học viên.
     * Firestore API: collection("students").add(student) – Firestore tự sinh mã document.
     * @param student đối tượng cần thêm
     * @param callback onSuccess(mã document mới) hoặc onFailure(e)
     */
    public void addStudent(Student student, @NonNull DataCallback<String> callback) {
        db.collection(COLLECTION)
                .add(student)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Lấy toàn bộ học viên.
     * Firestore API: collection("students").get(); mỗi document được chuyển thành đối tượng bằng toObject() và gán lại id.
     * @param callback onSuccess(danh sách) hoặc onFailure(e)
     */
    public void getAllStudents(@NonNull DataCallback<ArrayList<Student>> callback) {
        db.collection(COLLECTION)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<Student> list = new ArrayList<>();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : query) {
                        Student s = doc.toObject(Student.class);
                        s.setId(doc.getId());
                        list.add(s);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    //Danh sách học viên của một lớp
    public void getStudentsByClassId(String classId, @NonNull DataCallback<ArrayList<Student>> callback) {
        db.collection(COLLECTION)
                .whereEqualTo("classId", classId)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<Student> list = new ArrayList<>();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : query) {
                        Student s = doc.toObject(Student.class);
                        s.setId(doc.getId());
                        list.add(s);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // ** Hồ sơ học viên theo tài khoản đăng nhập
    public void getStudentByUid(String uid, @NonNull DataCallback<Student> callback) {
        db.collection(COLLECTION)
                .whereEqualTo("uid", uid)
                .limit(1)
                .get()
                .addOnSuccessListener(query -> {
                    Student s = null;
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : query) {
                        s = doc.toObject(Student.class);
                        s.setId(doc.getId());
                    }
                    callback.onSuccess(s);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Cập nhật học viên theo mã document.
     * Firestore API: collection("students").document(id).set(student) – ghi đè toàn bộ document.
     * @param student đối tượng đã sửa (phải có id)
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void updateStudent(Student student, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(student.getId())
                .set(student)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Xóa học viên theo mã document.
     * Firestore API: collection("students").document(id).delete().
     * @param id mã document cần xóa
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void deleteStudent(String id, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(id)
                .delete()
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}
