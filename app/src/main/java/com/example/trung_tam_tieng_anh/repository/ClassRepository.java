package com.example.trung_tam_tieng_anh.repository;

import androidx.annotation.NonNull;

import com.example.trung_tam_tieng_anh.model.ClassRoom;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

/**
 * Truy cập collection "classes" (lớp học).
 */
public class ClassRepository {

    public static final String COLLECTION = "classes";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Thêm mới một lớp học.
     * Firestore API: collection("classes").add(classRoom) – Firestore tự sinh mã document.
     * @param classRoom đối tượng cần thêm
     * @param callback onSuccess(mã document mới) hoặc onFailure(e)
     */
    public void addClass(ClassRoom classRoom, @NonNull DataCallback<String> callback) {
        db.collection(COLLECTION)
                .add(classRoom)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Lấy toàn bộ lớp học.
     * Firestore API: collection("classes").get(); mỗi document được chuyển thành đối tượng bằng toObject() và gán lại id.
     * @param callback onSuccess(danh sách) hoặc onFailure(e)
     */
    public void getAllClasses(@NonNull DataCallback<ArrayList<ClassRoom>> callback) {
        db.collection(COLLECTION)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<ClassRoom> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        ClassRoom c = doc.toObject(ClassRoom.class);
                        c.setId(doc.getId());
                        list.add(c);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /** giáo viên xem các lớp mình phụ trách (lọc theo uid đăng nhập). */
    public void getClassesByTeacherUid(String teacherUid, @NonNull DataCallback<ArrayList<ClassRoom>> callback) {
        db.collection(COLLECTION)
                .whereEqualTo("teacherUid", teacherUid)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<ClassRoom> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        ClassRoom c = doc.toObject(ClassRoom.class);
                        c.setId(doc.getId());
                        list.add(c);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Lấy một lớp học theo mã document.
     * Firestore API: collection("classes").document(id).get().
     * @param id mã lớp
     * @param callback onSuccess(lớp học) hoặc onFailure(e)
     */
    public void getClassById(String id, @NonNull DataCallback<ClassRoom> callback) {
        if (id == null || id.isEmpty()) {
            callback.onSuccess(null);
            return;
        }
        db.collection(COLLECTION)
                .document(id)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        ClassRoom c = doc.toObject(ClassRoom.class);
                        if (c != null) c.setId(doc.getId());
                        callback.onSuccess(c);
                    } else {
                        callback.onSuccess(null);
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Cập nhật lớp học theo mã document.
     * Firestore API: collection("classes").document(id).set(classRoom) – ghi đè toàn bộ document.
     * @param classRoom đối tượng đã sửa (phải có id)
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void updateClass(ClassRoom classRoom, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(classRoom.getId())
                .set(classRoom)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Xóa lớp học theo mã document.
     * Firestore API: collection("classes").document(id).delete().
     * @param id mã document cần xóa
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void deleteClass(String id, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(id)
                .delete()
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}
