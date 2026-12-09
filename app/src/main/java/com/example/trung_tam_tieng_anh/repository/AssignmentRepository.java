package com.example.trung_tam_tieng_anh.repository;

import androidx.annotation.NonNull;

import com.example.trung_tam_tieng_anh.model.Assignment;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Truy cập collection "assignments" (bài tập của lớp).
 */
public class AssignmentRepository {

    public static final String COLLECTION = "assignments";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Thêm mới một bài tập.
     * Firestore API: collection("assignments").add(a) – Firestore tự sinh mã document.
     * @param a đối tượng cần thêm
     * @param callback onSuccess(mã document mới) hoặc onFailure(e)
     */
    public void addAssignment(Assignment a, @NonNull DataCallback<String> callback) {
        db.collection(COLLECTION)
                .add(a)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(callback::onFailure);
    }

    /** Bài tập của một lớp, mới nhất lên đầu (sắp xếp phía client để không cần index). */
    public void getByClassId(String classId, @NonNull DataCallback<ArrayList<Assignment>> callback) {
        db.collection(COLLECTION)
                .whereEqualTo("classId", classId)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<Assignment> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        Assignment a = doc.toObject(Assignment.class);
                        a.setId(doc.getId());
                        list.add(a);
                    }
                    Collections.sort(list, (x, y) -> Long.compare(y.getCreatedAt(), x.getCreatedAt()));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Cập nhật bài tập theo mã document.
     * Firestore API: collection("assignments").document(id).set(a) – ghi đè toàn bộ document.
     * @param a đối tượng đã sửa (phải có id)
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void updateAssignment(Assignment a, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(a.getId())
                .set(a)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Xóa bài tập theo mã document.
     * Firestore API: collection("assignments").document(id).delete().
     * @param id mã document cần xóa
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void deleteAssignment(String id, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(id)
                .delete()
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}
