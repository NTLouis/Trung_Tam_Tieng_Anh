package com.example.trung_tam_tieng_anh.repository;

import androidx.annotation.NonNull;

import com.example.trung_tam_tieng_anh.model.Teacher;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

/**
 * Truy cập collection "teachers" trên Firestore.
 */
public class TeacherRepository {

    public static final String COLLECTION = "teachers";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Thêm mới một giáo viên.
     * Firestore API: collection("teachers").add(teacher) – Firestore tự sinh mã document.
     * @param teacher đối tượng cần thêm
     * @param callback onSuccess(mã document mới) hoặc onFailure(e)
     */
    public void addTeacher(Teacher teacher, @NonNull DataCallback<String> callback) {
        db.collection(COLLECTION)
                .add(teacher)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Lấy toàn bộ giáo viên.
     * Firestore API: collection("teachers").get(); mỗi document được chuyển thành đối tượng bằng toObject() và gán lại id.
     * @param callback onSuccess(danh sách) hoặc onFailure(e)
     */
    public void getAllTeachers(@NonNull DataCallback<ArrayList<Teacher>> callback) {
        db.collection(COLLECTION)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<Teacher> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        Teacher t = doc.toObject(Teacher.class);
                        t.setId(doc.getId());
                        list.add(t);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Cập nhật giáo viên theo mã document.
     * Firestore API: collection("teachers").document(id).set(teacher) – ghi đè toàn bộ document.
     * @param teacher đối tượng đã sửa (phải có id)
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void updateTeacher(Teacher teacher, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(teacher.getId())
                .set(teacher)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Xóa giáo viên theo mã document.
     * Firestore API: collection("teachers").document(id).delete().
     * @param id mã document cần xóa
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void deleteTeacher(String id, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(id)
                .delete()
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}
