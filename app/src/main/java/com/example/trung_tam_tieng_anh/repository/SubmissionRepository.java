package com.example.trung_tam_tieng_anh.repository;

import androidx.annotation.NonNull;

import com.example.trung_tam_tieng_anh.model.Submission;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

/**
 * Truy cập collection "submissions" (bài nộp).
 * Mỗi học viên chỉ có 1 bài nộp cho 1 bài tập -> dùng doc id cố định "assignmentId_studentId"
 * để nộp lại là ghi đè, không bị nhân đôi.
 */
public class SubmissionRepository {

    public static final String COLLECTION = "submissions";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Tạo mã document cố định cho bài nộp: assignmentId_studentId.
     * Nhờ vậy mỗi học viên chỉ có một bài nộp cho mỗi bài tập.
     * @param assignmentId mã bài tập
     * @param studentId mã học viên
     * @return mã document
     */
    private static String docId(String assignmentId, String studentId) {
        return assignmentId + "_" + studentId;
    }

    /**
     * Nộp (hoặc nộp lại) bài; nộp lại sẽ ghi đè bài cũ.
     * Firestore API: collection("submissions").document(assignmentId_studentId).set(s).
     * @param s bài nộp
     * @param callback onSuccess(null) hoặc onFailure(e)
     */
    public void submit(Submission s, @NonNull DataCallback<Void> callback) {
        db.collection(COLLECTION)
                .document(docId(s.getAssignmentId(), s.getStudentId()))
                .set(s)
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(callback::onFailure);
    }

    /** Bài nộp của một bài tập (giáo viên xem ai đã nộp). */
    public void getByAssignmentId(String assignmentId, @NonNull DataCallback<ArrayList<Submission>> callback) {
        query(db.collection(COLLECTION).whereEqualTo("assignmentId", assignmentId), callback);
    }

    /** Bài nộp của một học viên (để biết học viên đã nộp bài nào). */
    public void getByStudentId(String studentId, @NonNull DataCallback<ArrayList<Submission>> callback) {
        query(db.collection(COLLECTION).whereEqualTo("studentId", studentId), callback);
    }

    /** Bài nộp trong một lớp (dùng cho bảng tình trạng lớp). */
    public void getByClassId(String classId, @NonNull DataCallback<ArrayList<Submission>> callback) {
        query(db.collection(COLLECTION).whereEqualTo("classId", classId), callback);
    }

    /**
     * Chạy một truy vấn bài nộp và chuyển kết quả thành danh sách Submission
     * (dùng chung cho các hàm getBy...).
     * Firestore API: query.get(), mỗi document -> toObject(Submission.class).
     * @param q truy vấn đã dựng sẵn (whereEqualTo ...)
     * @param callback onSuccess(danh sách bài nộp) hoặc onFailure(e)
     */
    private void query(com.google.firebase.firestore.Query q, @NonNull DataCallback<ArrayList<Submission>> callback) {
        q.get()
                .addOnSuccessListener(query -> {
                    ArrayList<Submission> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : query) {
                        Submission s = doc.toObject(Submission.class);
                        s.setId(doc.getId());
                        list.add(s);
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(callback::onFailure);
    }
}
