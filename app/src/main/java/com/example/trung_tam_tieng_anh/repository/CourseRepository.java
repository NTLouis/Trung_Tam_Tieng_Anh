package com.example.trung_tam_tieng_anh.repository;

import androidx.annotation.NonNull;

import com.example.trung_tam_tieng_anh.model.Course;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

/**
 * Truy cập collection "courses" (khóa học).
 */
public class CourseRepository {

    public static final String COLLECTION = "courses";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Thêm mới một khóa học.
     * Firestore API: collection("courses").add(course) – Firestore tự sinh mã document.
     * @param course đối tượng cần thêm
     * @param callback onSuccess(mã document mới) hoặc onFailure(e)
     */
    public void addCourse(Course course, @NonNull DataCallback<String> callback) {
        db.collection(COLLECTION)
                .add(course)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Lấy toàn bộ khóa học.
     * Firestore API: collection("courses").get(); mỗi document được chuyển thành đối tượng bằng toObject() và gán lại id.
     * @param callback onSuccess(danh sách) hoặc onFailure(e)
     */
    public void getAllCourses(@NonNull DataCallback<ArrayList<Course>> callback) {
        db.collection(COLLECTION)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<Course> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        Course c = doc.toObject(Course.class);
                        c.setId(doc.getId());
                        list.add(c);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Cập nhật khóa học theo mã document.
     * Firestore API: collection("courses").document(id).set(course) – ghi đè toàn bộ document.
     * @param course đối tượng đã sửa (phải có id)
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void updateCourse(Course course, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(course.getId())
                .set(course)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /**
     * Xóa khóa học theo mã document.
     * Firestore API: collection("courses").document(id).delete().
     * @param id mã document cần xóa
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void deleteCourse(String id, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(id)
                .delete()
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }
}
