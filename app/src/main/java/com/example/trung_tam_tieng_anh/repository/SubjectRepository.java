package com.example.trung_tam_tieng_anh.repository;

import androidx.annotation.NonNull;

import com.example.trung_tam_tieng_anh.model.Subject;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

/**
 * Truy cập collection "subjects" (danh mục ngôn ngữ/môn giảng dạy).
 */
public class SubjectRepository {

    public static final String COLLECTION = "subjects";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Thêm mới một ngôn ngữ giảng dạy.
     * Firestore API: collection("subjects").add(subject) – Firestore tự sinh mã document.
     * @param subject đối tượng cần thêm
     * @param callback onSuccess(mã document mới) hoặc onFailure(e)
     */
    public void addSubject(Subject subject, @NonNull DataCallback<String> callback) {
        db.collection(COLLECTION)
                .add(subject)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Lấy toàn bộ ngôn ngữ giảng dạy.
     * Firestore API: collection("subjects").get(); mỗi document được chuyển thành đối tượng bằng toObject() và gán lại id.
     * @param callback onSuccess(danh sách) hoặc onFailure(e)
     */
    public void getAllSubjects(@NonNull DataCallback<ArrayList<Subject>> callback) {
        db.collection(COLLECTION)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<Subject> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        Subject s = doc.toObject(Subject.class);
                        s.setId(doc.getId());
                        list.add(s);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Cập nhật ngôn ngữ giảng dạy theo mã document.
     * Firestore API: collection("subjects").document(id).set(subject) – ghi đè toàn bộ document.
     * @param subject đối tượng đã sửa (phải có id)
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void updateSubject(Subject subject, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(subject.getId())
                .set(subject)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Xóa ngôn ngữ giảng dạy theo mã document.
     * Firestore API: collection("subjects").document(id).delete().
     * @param id mã document cần xóa
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void deleteSubject(String id, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(id)
                .delete()
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}
