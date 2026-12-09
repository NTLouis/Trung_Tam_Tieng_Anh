package com.example.trung_tam_tieng_anh.repository;

import androidx.annotation.NonNull;

import com.example.trung_tam_tieng_anh.model.Attendance;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

/**
 * Truy cập collection "attendance".
 * Dùng document id cố định = classId_date_studentId để mỗi (học viên, lớp, ngày) chỉ có 1 bản ghi
 * -> lưu là "upsert" (ghi đè), không sinh trùng.
 */
public class AttendanceRepository {

    public static final String COLLECTION = "attendance";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Lưu (thêm hoặc ghi đè) một bản ghi điểm danh.
     * Mã document ghép classId_date_studentId, nên điểm danh lại cùng buổi sẽ ghi đè chứ không tạo bản trùng.
     * Firestore API: collection("attendance").document(docId).set(a).
     * @param a bản ghi điểm danh
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void saveAttendance(Attendance a, @NonNull DataCallback<Void> callback) {
        String docId = a.getClassId() + "_" + a.getDate() + "_" + a.getStudentId();
        db.collection(COLLECTION)
                .document(docId)
                .set(a)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /** Điểm danh của một lớp trong một ngày (để giáo viên tải lại trạng thái đã lưu). */
    public void getByClassAndDate(String classId, String date, @NonNull DataCallback<ArrayList<Attendance>> callback) {
        db.collection(COLLECTION)
                .whereEqualTo("classId", classId)
                .whereEqualTo("date", date)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<Attendance> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        Attendance a = doc.toObject(Attendance.class);
                        a.setId(doc.getId());
                        list.add(a);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /** Toàn bộ bản ghi điểm danh */
    public void getAll(@NonNull DataCallback<ArrayList<Attendance>> callback) {
        db.collection(COLLECTION)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<Attendance> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        Attendance a = doc.toObject(Attendance.class);
                        a.setId(doc.getId());
                        list.add(a);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /** Toàn bộ điểm danh của một lớp (dùng cho bảng tình trạng lớp). */
    public void getByClassId(String classId, @NonNull DataCallback<ArrayList<Attendance>> callback) {
        db.collection(COLLECTION)
                .whereEqualTo("classId", classId)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<Attendance> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        Attendance a = doc.toObject(Attendance.class);
                        a.setId(doc.getId());
                        list.add(a);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }

    /** Lịch sử điểm danh của một học viên */
    public void getByStudentId(String studentId, @NonNull DataCallback<ArrayList<Attendance>> callback) {
        db.collection(COLLECTION)
                .whereEqualTo("studentId", studentId)
                .get()
                .addOnSuccessListener(query -> {
                    ArrayList<Attendance> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        Attendance a = doc.toObject(Attendance.class);
                        a.setId(doc.getId());
                        list.add(a);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }
}
