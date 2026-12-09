package com.example.trung_tam_tieng_anh.validation;


import android.widget.EditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Gom các ô của một form. Khi bấm Lưu gọi validateAll():
 *  - Kiểm tra TẤT CẢ ô (kể cả ô chưa đụng tới), tô đỏ mọi ô sai.
 *  - Còn ô sai -> đưa con trỏ tới ô sai đầu tiên, KHÔNG lưu.
 *  - Mọi ô hợp lệ (kể cả kiểm tra trùng trên Firestore) -> chạy onValid để lưu.
 *
 * Ví dụ:
 *   form.add(edtEmail, new RequiredRule("Vui lòng nhập email"), new EmailRule());
 *   btnSave.setOnClickListener(v -> form.validateAll(this::save));
 */
public class FormValidator {

    private final List<FieldValidator> fields = new ArrayList<>();
    private boolean checking = false;   // đang chờ Firestore -> bỏ qua lần bấm Lưu thứ hai

    /**
     * Thêm một ô vào form.
     * @param edit ô nhập
     * @param rules các quy tắc kiểm tra tức thời của ô
     * @return FieldValidator vừa tạo (để gắn thêm quy tắc hỏi Firestore nếu cần)
     */
    public FieldValidator add(EditText edit, ValidationRule... rules) {
        FieldValidator field = new FieldValidator(edit, rules);
        fields.add(field);
        return field;
    }

    /**
     * Kiểm tra toàn bộ form khi bấm Lưu: chạy quy tắc tức thời của mọi ô trước,
     * đạt hết mới chạy các quy tắc hỏi Firestore.
     * Còn ô sai -> đưa con trỏ tới ô sai đầu tiên; tất cả hợp lệ -> gọi onValid.
     * @param onValid hành động lưu dữ liệu
     */
    public void validateAll(Runnable onValid) {
        if (checking) return;

        FieldValidator firstInvalid = null;
        for (FieldValidator f : fields) {
            if (!f.validateSync() && firstInvalid == null) firstInvalid = f;
        }
        if (firstInvalid != null) {
            firstInvalid.focus();
            return;
        }

        List<FieldValidator> asyncFields = new ArrayList<>();
        for (FieldValidator f : fields) {
            if (f.hasAsyncRules()) asyncFields.add(f);
        }
        if (asyncFields.isEmpty()) {
            onValid.run();
            return;
        }

        checking = true;
        final int[] pending = {asyncFields.size()};
        final boolean[] allValid = {true};
        for (FieldValidator f : asyncFields) {
            f.validate(valid -> {
                if (!valid) allValid[0] = false;
                pending[0]--;
                if (pending[0] == 0) {
                    checking = false;
                    if (allValid[0]) {
                        onValid.run();
                    } else {
                        focusFirstInvalid();
                    }
                }
            });
        }
    }

    /** Xóa báo đỏ của mọi ô (gọi sau khi xóa trắng form). */
    public void clearErrors() {
        for (FieldValidator f : fields) f.clearError();
    }

    /**
     * Đưa con trỏ tới ô đang báo lỗi đầu tiên (theo thứ tự đã thêm vào form).
     */
    private void focusFirstInvalid() {
        for (FieldValidator f : fields) {
            if (f.hasError()) {
                f.focus();
                return;
            }
        }
    }
}
