package com.example.trung_tam_tieng_anh.activity;


import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trung_tam_tieng_anh.R;
import com.example.trung_tam_tieng_anh.model.Subject;
import com.example.trung_tam_tieng_anh.repository.DataCallback;
import com.example.trung_tam_tieng_anh.repository.SubjectRepository;
import com.example.trung_tam_tieng_anh.validation.FormValidator;
import com.example.trung_tam_tieng_anh.validation.NotInListRule;
import com.example.trung_tam_tieng_anh.validation.RequiredRule;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;

/**
 * Quản lý danh mục Ngôn ngữ / Môn học (subjects): thêm/sửa/xóa.
 * Dùng AlertDialog cho thao tác thêm/sửa để gọn (không cần activity con).
 */
public class SubjectListActivity extends AppCompatActivity {

    ListView lvSubject;
    Button btnAddSubject;

    SubjectRepository subjectRepository;
    ArrayList<Subject> subjects = new ArrayList<>();
    ArrayAdapter<Subject> adapter;

    /**
     * Màn danh mục ngôn ngữ giảng dạy: nút Thêm; chạm một ngôn ngữ để sửa / xóa.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_list);

        subjectRepository = new SubjectRepository();
        lvSubject = findViewById(R.id.lvSubject);
        lvSubject.setEmptyView(findViewById(R.id.empty));
        btnAddSubject = findViewById(R.id.btnAddSubject);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, subjects);
        lvSubject.setAdapter(adapter);

        btnAddSubject.setOnClickListener(v -> showAddDialog());
        lvSubject.setOnItemClickListener((parent, view, position, id) ->
                showItemOptions(subjects.get(position)));

        loadSubjects();
    }

    /**
     * Tải danh mục ngôn ngữ (SubjectRepository.getAllSubjects) và hiển thị.
     */
    private void loadSubjects() {
        subjectRepository.getAllSubjects(new DataCallback<ArrayList<Subject>>() {
            @Override
            public void onSuccess(ArrayList<Subject> data) {
                subjects.clear();
                subjects.addAll(data);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Exception e) {
                Toast.makeText(SubjectListActivity.this, "Không tải được danh sách: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Mở hộp thoại thêm ngôn ngữ mới.
     */
    private void showAddDialog() {
        showSubjectDialog(null);
    }

    /**
     * Hiện lựa chọn Sửa / Xóa cho ngôn ngữ được chạm.
     * @param subject ngôn ngữ được chọn
     */
    private void showItemOptions(Subject subject) {
        new AlertDialog.Builder(this)
                .setTitle(subject.getName())
                .setItems(new String[]{"Sửa", "Xóa"}, (dialog, which) -> {
                    if (which == 0) {
                        showEditDialog(subject);
                    } else {
                        confirmDelete(subject);
                    }
                })
                .show();
    }

    /**
     * Mở hộp thoại sửa tên ngôn ngữ.
     * @param subject ngôn ngữ cần sửa
     */
    private void showEditDialog(Subject subject) {
        showSubjectDialog(subject);
    }

    /** subject == null: thêm mới; ngược lại: sửa. */
    private void showSubjectDialog(Subject subject) {
        boolean isEdit = subject != null;
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_single_input, null);
        TextInputLayout tilInput = dialogView.findViewById(R.id.tilInput);
        EditText edtInput = dialogView.findViewById(R.id.edtInput);
        tilInput.setHint("Tên ngôn ngữ (vd Tiếng Anh)");
        edtInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        if (isEdit) edtInput.setText(subject.getName());

        // Tên bắt buộc và không trùng ngôn ngữ đã có (tên của chính mục đang sửa không tính)
        FormValidator form = new FormValidator();
        form.add(edtInput, new RequiredRule("Vui lòng nhập tên ngôn ngữ"),
                new NotInListRule(this::subjectNames, isEdit ? subject.getName() : null, "Ngôn ngữ này đã có"));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Sửa ngôn ngữ" : "Thêm ngôn ngữ")
                .setView(dialogView)
                .setPositiveButton(isEdit ? "Lưu" : "Thêm", null)   // tự xử lý để không đóng khi dữ liệu sai
                .setNegativeButton("Hủy", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v ->
                form.validateAll(() -> {
                    String name = edtInput.getText().toString().trim();
                    if (isEdit) {
                        subject.setName(name);
                        subjectRepository.updateSubject(subject, new DataCallback<Void>() {
                            @Override
                            public void onSuccess(Void x) {
                                loadSubjects();
                            }

                            @Override
                            public void onFailure(Exception e) {
                                Toast.makeText(SubjectListActivity.this, "Sửa thất bại: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            }
                        });
                    } else {
                        subjectRepository.addSubject(new Subject(null, name), new DataCallback<String>() {
                            @Override
                            public void onSuccess(String id) {
                                loadSubjects();
                            }

                            @Override
                            public void onFailure(Exception e) {
                                Toast.makeText(SubjectListActivity.this, "Thêm thất bại: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                    dialog.dismiss();
                })));
        dialog.show();
    }

    /**
     * @return tên các ngôn ngữ hiện có (dùng cho quy tắc không trùng tên)
     */
    private ArrayList<String> subjectNames() {
        ArrayList<String> names = new ArrayList<>();
        for (Subject sub : subjects) names.add(sub.getName());
        return names;
    }

    /**
     * Hỏi xác nhận trước khi xóa, đồng ý thì gọi repository để xóa.
     * @param subject ngôn ngữ cần xóa
     */
    private void confirmDelete(Subject subject) {
        new AlertDialog.Builder(this)
                .setTitle("Xác Nhận")
                .setMessage("Xóa \"" + subject.getName() + "\"?")
                .setPositiveButton("Xóa", (dialog, which) ->
                        subjectRepository.deleteSubject(subject.getId(), new DataCallback<Void>() {
                            @Override
                            public void onSuccess(Void d) {
                                loadSubjects();
                            }

                            @Override
                            public void onFailure(Exception e) {
                                Toast.makeText(SubjectListActivity.this, "Xóa thất bại: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            }
                        }))
                .setNegativeButton("Hủy", null)
                .show();
    }
}
