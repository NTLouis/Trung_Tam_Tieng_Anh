# Ứng dụng Quản lý trung tâm ngoại ngữ (Android)

Ứng dụng Android quản lý trung tâm ngoại ngữ với ba vai trò **Quản trị viên**, **Giáo viên** và **Học viên**.
Dữ liệu lưu trên **Firebase Cloud Firestore**, đăng nhập bằng **Firebase Authentication**.

- Sinh viên: Nguyễn Đức Tú – K23DTCN401
- Môn học: Kỹ thuật lập trình hướng đối tượng
- Ngôn ngữ: Java, giao diện XML (Material Design)

## Chức năng

| Vai trò | Chức năng |
|---|---|
| Quản trị viên | Quản lý học viên, giáo viên (thêm kèm cấp tài khoản đăng nhập), danh mục ngôn ngữ, khóa học, lớp học; phân công giáo viên phụ trách lớp; thống kê |
| Giáo viên | Xem lớp phụ trách, danh sách học viên, nhập điểm, điểm danh theo buổi (3 mức), giao bài tập, xem bài nộp, bảng tình trạng lớp |
| Học viên | Xem hồ sơ, lớp, lịch học; bảng điểm; lịch sử điểm danh; xem và nộp bài tập (văn bản hoặc đường link) |
| Tất cả | Đăng nhập, bắt buộc đổi mật khẩu ở lần đăng nhập đầu, đăng xuất |

Mọi form nhập liệu được kiểm tra ngay khi rời ô (báo viền đỏ), kiểm tra trùng mã học viên / mã giáo viên / email trên Firestore.

## Cấu trúc mã nguồn

```
app/src/main/java/com/example/trung_tam_tieng_anh/
├── model/        Lớp thực thể (User, Student, Teacher, Subject, Course, ClassRoom, Grade, Attendance, Assignment, Submission)
├── repository/   Truy cập Firestore (mỗi collection một Repository), DataCallback<T>, AccountProvisioner
├── validation/   Bộ kiểm tra dữ liệu nhập (ValidationRule, FormatRule, các Rule, FieldValidator, FormValidator)
├── util/         Validator – hàm kiểm tra dùng chung
├── adapter/      Các ArrayAdapter hiển thị danh sách lên ListView
└── activity/     Các màn hình (Activity)
app/src/main/res/  Layout XML, chuỗi, màu, theme, ảnh
firestore.rules    Luật bảo mật Firestore theo vai trò
```

## Cài đặt và chạy

### Yêu cầu
- Android Studio (bản mới), JDK 17 trở lên, Android SDK 36.
- Điện thoại hoặc máy ảo Android 7.0 (API 24) trở lên, có Internet.
- Đặt thư mục dự án ở đường dẫn **không có dấu tiếng Việt** (Gradle báo lỗi với đường dẫn có dấu).

### Cấu hình Firebase
1. Tạo project trên Firebase Console, thêm ứng dụng Android với package `com.example.trung_tam_tieng_anh`, tải `google-services.json` đặt vào thư mục `app/` (repo đã kèm sẵn file của project hiện tại).
2. **Authentication** → bật phương thức **Email/Password**.
3. **Firestore Database** → tạo CSDL (Cloud Firestore).
4. **Firestore → Rules** → dán nội dung `firestore.rules` → **Publish**.
5. Tạo tài khoản quản trị đầu tiên: Authentication → Add user (email, mật khẩu) → copy **UID**; Firestore → collection `users` → document ID = UID, các field: `email` (string), `role` = `admin` (string), `mustChangePassword` = `false` (boolean).

### Build và chạy
1. Mở thư mục dự án bằng Android Studio, chờ Gradle Sync.
2. Cắm điện thoại (bật USB debugging) hoặc mở máy ảo, bấm **Run**.
3. Hoặc dòng lệnh: `gradlew assembleDebug`, cài file `app/build/outputs/apk/debug/app-debug.apk` bằng `adb install -r`.

### Lưu ý
- Tài khoản học viên / giáo viên do quản trị viên tạo có mật khẩu mặc định `123456`, bắt buộc đổi ở lần đăng nhập đầu.
- Lỗi "client is offline": chưa tạo Firestore Database hoặc thiết bị không có Internet.
- Lỗi `PERMISSION_DENIED`: chưa Publish `firestore.rules` hoặc tài khoản chưa có document `users/{uid}`.
- `targetSdk` để 34 để giao diện không bị thanh trạng thái che trên Android 15 trở lên.
