package com.example.trung_tam_tieng_anh.repository;

import androidx.annotation.NonNull;

import com.example.trung_tam_tieng_anh.model.Grade;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

/**
 * Truy cập collection "grades". Truy vấn theo (studentId, classId) chỉ dùng 2 điều kiện bằng
 * nên không cần composite index.
 */
public class GradeRepository {

    public static final String COLLECTION = "grades";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Thêm mới một đầu điểm.
     * Firestore API: collection("grades").add(grade) – Firestore tự sinh mã document.
     * @param grade đối tượng cần thêm
     * @param callback onSuccess(mã document mới) hoặc onFailure(e)
     */
    public void addGrade(Grade grade, @NonNull DataCallback<String> callback) {
        db.collection(COLLECTION)
                .add(grade)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Lấy các đầu điểm của một học viên trong một lớp.
     * Firestore API: collection("grades").whereEqualTo("studentId", ...).whereEqualTo("classId", ...).get().
     * @param studentId mã học viên
     * @param classId mã lớp
     * @param callback onSuccess(danh sách đầu điểm) hoặc onFailure(e)
     */
    public void getGrades(String studentId, String classId, @NonNull DataCallback<ArrayList<Grade>> callback) {
        db.collection(COLLECTION)
                .whereEqualTo("studentId", studentId)
                .whereEqualTo("classId", classId)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<Grade> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        Grade g = doc.toObject(Grade.class);
                        g.setId(doc.getId());
                        list.add(g);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Cập nhật đầu điểm theo mã document.
     * Firestore API: collection("grades").document(id).set(grade) – ghi đè toàn bộ document.
     * @param grade đối tượng đã sửa (phải có id)
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void updateGrade(Grade grade, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(grade.getId())
                .set(grade)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Xóa đầu điểm theo mã document.
     * Firestore API: collection("grades").document(id).delete().
     * @param id mã document cần xóa
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void deleteGrade(String id, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(id)
                .delete()
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}
