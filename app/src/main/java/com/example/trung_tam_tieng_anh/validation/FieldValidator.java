package com.example.trung_tam_tieng_anh.validation;


import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewParent;
import android.widget.EditText;

import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Gắn một ô nhập với danh sách quy tắc và tự quản lý việc báo lỗi:
 *  - Rời ô (mất focus)  -> kiểm tra; sai thì viền đỏ + dòng lỗi dưới ô.
 *  - Ô đang báo đỏ mà người dùng gõ tiếp -> kiểm tra lại ngay, đúng là hết đỏ.
 *  - Ô chưa từng báo đỏ thì khi đang gõ lần đầu không bị làm phiền.
 *
 * Quy tắc bất đồng bộ (hỏi Firestore) chỉ chạy khi rời ô / khi bấm Lưu,
 * không chạy theo từng phím gõ để tránh gửi quá nhiều truy vấn.
 */
public class FieldValidator {

    public interface Callback {
        void onDone(boolean valid);
    }

    private final EditText edit;
    private final TextInputLayout layout;   // null nếu ô không nằm trong TextInputLayout
    private final List<ValidationRule> rules = new ArrayList<>();
    private final List<AsyncValidationRule> asyncRules = new ArrayList<>();

    private boolean errorShown = false;
    private int asyncSeq = 0;               // bỏ qua kết quả truy vấn đã cũ khi người dùng gõ tiếp

    /**
     * Gắn ô nhập với các quy tắc và đăng ký sự kiện:
     * rời ô -> kiểm tra; ô đang báo lỗi mà người dùng gõ tiếp -> kiểm tra lại ngay.
     * @param edit ô nhập cần kiểm tra
     * @param rules các quy tắc tức thời (kiểm tra theo thứ tự, dừng ở lỗi đầu tiên)
     */
    public FieldValidator(EditText edit, ValidationRule... rules) {
        this.edit = edit;
        this.layout = findTextInputLayout(edit);
        this.rules.addAll(Arrays.asList(rules));

        edit.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) validate(null);
        });
        edit.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (errorShown) validateSync();
            }
        });
    }

    /** Thêm quy tắc cần hỏi Firestore (vd không trùng mã). */
    public FieldValidator addAsyncRule(AsyncValidationRule rule) {
        asyncRules.add(rule);
        return this;
    }

    /**
     * Kiểm tra lại ô này khi một ô khác thay đổi (vd Xác nhận mật khẩu phụ thuộc Mật khẩu mới).
     * Chỉ kiểm tra khi ô này đã có nội dung, để không báo đỏ ô người dùng chưa đụng tới.
     */
    public FieldValidator revalidateWhenChanged(EditText other) {
        other.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (errorShown || !getValue().isEmpty()) validateSync();
            }
        });
        return this;
    }

    /**
     * @return giá trị hiện tại của ô, đã bỏ khoảng trắng đầu/cuối
     */
    public String getValue() {
        return edit.getText().toString().trim();
    }

    /**
     * @return true nếu ô đang hiển thị lỗi
     */
    public boolean hasError() {
        return errorShown;
    }

    /**
     * @return true nếu ô có quy tắc cần hỏi Firestore
     */
    public boolean hasAsyncRules() {
        return !asyncRules.isEmpty();
    }

    /** Kiểm tra các quy tắc tức thời; hiển thị lỗi đầu tiên gặp phải. */
    public boolean validateSync() {
        String value = getValue();
        for (ValidationRule rule : rules) {
            String error = rule.validate(value);
            if (error != null) {
                showError(error);
                return false;
            }
        }
        clearError();
        return true;
    }

    /** Kiểm tra đầy đủ: quy tắc tức thời trước, đạt rồi mới đến quy tắc hỏi Firestore. */
    public void validate(Callback callback) {
        if (!validateSync()) {
            if (callback != null) callback.onDone(false);
            return;
        }
        if (asyncRules.isEmpty()) {
            if (callback != null) callback.onDone(true);
            return;
        }
        runAsync(0, getValue(), ++asyncSeq, callback);
    }

    /** Dùng khi giá trị được đặt bằng code (vd chọn ngày từ DatePicker) thay vì gõ tay. */
    public void validateNow() {
        validate(null);
    }

    /**
     * Đưa con trỏ nhập liệu tới ô này.
     */
    public void focus() {
        edit.requestFocus();
    }

    /**
     * Chạy lần lượt các quy tắc bất đồng bộ (đệ quy theo index), dừng ở lỗi đầu tiên.
     * Kết quả đến sau khi người dùng đã gõ tiếp (seq hoặc giá trị đã đổi) sẽ bị bỏ qua.
     * @param index vị trí quy tắc đang chạy
     * @param value giá trị được kiểm tra
     * @param seq số thứ tự của lần kiểm tra
     * @param callback nhận kết quả cuối cùng (có thể null)
     */
    private void runAsync(int index, String value, int seq, Callback callback) {
        if (index >= asyncRules.size()) {
            if (callback != null) callback.onDone(true);
            return;
        }
        asyncRules.get(index).validate(value, error -> {
            // Người dùng đã gõ tiếp trong lúc chờ -> kết quả này không còn đúng, bỏ qua
            if (seq != asyncSeq || !value.equals(getValue())) {
                if (callback != null) callback.onDone(false);
                return;
            }
            if (error != null) {
                showError(error);
                if (callback != null) callback.onDone(false);
            } else {
                runAsync(index + 1, value, seq, callback);
            }
        });
    }

    /** Báo lỗi từ bên ngoài (vd Firebase báo email đã được dùng lúc lưu). */
    public void showError(String message) {
        errorShown = true;
        if (layout != null) {
            layout.setError(message);
        } else {
            edit.setError(message);
        }
    }

    /** Xóa trạng thái lỗi mà không kiểm tra lại (vd khi bấm Làm lại). */
    public void clearError() {
        errorShown = false;
        if (layout != null) {
            layout.setError(null);
            layout.setErrorEnabled(false);   // thu lại khoảng trống dành cho dòng lỗi
        } else {
            edit.setError(null);
        }
    }

    /** Ô nhập Material nằm bên trong TextInputLayout (qua một FrameLayout trung gian). */
    private static TextInputLayout findTextInputLayout(View view) {
        ViewParent parent = view.getParent();
        while (parent != null) {
            if (parent instanceof TextInputLayout) return (TextInputLayout) parent;
            parent = parent.getParent();
        }
        return null;
    }

    /** TextWatcher chỉ cần afterTextChanged. */
    private abstract static class SimpleWatcher implements TextWatcher {
        /**
         * Không dùng (chỉ cần afterTextChanged).
         */
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        /**
         * Không dùng (chỉ cần afterTextChanged).
         */
        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }
    }
}
