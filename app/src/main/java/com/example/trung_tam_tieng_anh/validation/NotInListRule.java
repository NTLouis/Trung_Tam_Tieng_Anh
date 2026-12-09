package com.example.trung_tam_tieng_anh.validation;

import java.util.Collection;
import java.util.function.Supplier;

/**
 * Không được trùng với các giá trị đã có trong danh sách (so sánh không phân biệt hoa thường).
 * Dùng cho tên khóa học / lớp học / ngôn ngữ — các màn này đã tải sẵn danh sách nên kiểm tra tại chỗ.
 *
 * existing là Supplier để luôn lấy danh sách mới nhất (danh sách được tải bất đồng bộ).
 * exceptValue: giá trị hiện tại của chính mục đang sửa, không tính là trùng (null khi thêm mới).
 */
public class NotInListRule extends FormatRule {

    private final Supplier<Collection<String>> existing;
    private final String exceptValue;

    /**
     * @param existing hàm trả về danh sách giá trị đã có (lấy mới ở mỗi lần kiểm tra)
     * @param exceptValue giá trị được phép trùng (giá trị cũ khi sửa), null nếu thêm mới
     * @param message thông báo khi bị trùng
     */
    public NotInListRule(Supplier<Collection<String>> existing, String exceptValue, String message) {
        super(message);
        this.existing = existing;
        this.exceptValue = exceptValue;
    }

    /**
     * @param value giá trị cần kiểm tra
     * @return true nếu không trùng giá trị nào trong danh sách (không phân biệt hoa thường)
     */
    @Override
    protected boolean isValid(String value) {
        if (exceptValue != null && value.equalsIgnoreCase(exceptValue.trim())) return true;
        for (String s : existing.get()) {
            if (s != null && value.equalsIgnoreCase(s.trim())) return false;
        }
        return true;
    }
}
