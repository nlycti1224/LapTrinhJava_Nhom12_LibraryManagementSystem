# Hệ thống Quản lý Thư viện (LibraryManager) — Java Nhóm 12

Ứng dụng desktop Java Swing (Maven + NetBeans) sử dụng giao diện **FlatLaf** và kết nối **Microsoft SQL Server (JDBC)** theo kiến trúc **MVC / DAO**.

## 1. Các phân hệ đã hoàn thiện (6/6)

| Phân hệ | Giao diện (`ui/`) | Nghiệp vụ (`dao/`) |
|---|---|---|
| CSDL & Model nền tảng | `MainFrame.java` | 8 bảng `LibraryDB` + 8 lớp `model/` |
| Thể loại, Tác giả & Sách | `BookPanel.java`, `CategoryAuthorPanel.java` | `CategoryDAO`, `AuthorDAO`, `BookDAO` |
| Độc giả & Thẻ thư viện | `ReaderPanel.java` | `ReaderDAO` |
| Mượn/Trả & Phí phạt | `BorrowPanel.java` | `BorrowDAO`, `FineDAO` |
| Nhân viên & Tài khoản (RBAC) | `StaffPanel.java` | `UserDAO` |
| Đăng nhập, Đổi mật khẩu & Thống kê | `LoginFrame.java`, `ReportPanel.java` | `AuthDAO`, `ReportDAO` |

## 2. Khởi tạo CSDL SQL Server (`LibraryDB`)

Chạy theo thứ tự trong SQL Server Management Studio (SSMS) hoặc `sqlcmd`:
1. `database/library_schema.sql` — Tạo `LibraryDB` và 8 bảng chuẩn hóa (`Users`, `Categories`, `Authors`, `Books`, `Readers`, `BorrowRecords`, `BorrowDetails`, `Fines`).
2. `database/library_seed.sql` — Nạp dữ liệu mẫu (`2` tài khoản, `5` thể loại, `6` tác giả, `20` đầu sách, `10` độc giả, `5` phiếu mượn, `2` phí phạt).

Tài khoản đăng nhập mặc định:
- **Admin:** `admin` / `123456` *(toàn quyền, thấy menu Nhân viên & Tài khoản)*
- **Thủ thư:** `thuthu` / `123456` *(ẩn menu Nhân viên & Tài khoản)*

## 3. Cấu hình kết nối & Chạy ứng dụng

1. Bật **TCP/IP** cổng `1433` trong *SQL Server Configuration Manager* và khởi động lại dịch vụ SQL Server.
2. Kiểm tra `USER` / `PASS` (mặc định `sa` / `123456`) trong `LibraryManager/src/main/java/com/nhom12/library/util/DBConnection.java`.
3. Mở thư mục `LibraryManager` bằng **Apache NetBeans** (**JDK 17+**) → chuột phải project → **Clean and Build** → **Run** (tự khởi chạy từ `com.nhom12.library.ui.LoginFrame`).
4. Hoặc chạy bằng dòng lệnh Maven trong `LibraryManager/`:
   ```bash
   mvn compile exec:java
   ```

## 4. Kiểm thử thực tế trên SQL Server (`49/49 PASS`)

Toàn bộ test nằm trong `LibraryManager/src/test/java/com/nhom12/library/`:
- `J12_12_BookCatalogTest` (`14/14 PASS`) — Thể loại, Tác giả, Sách & ràng buộc tồn kho/FK.
- `J12_13_ReaderTest` (`10/10 PASS`) — Độc giả, khóa/mở thẻ, lịch sử mượn 3 bảng & FK.
- `J12_14_BorrowFineTest` (`10/10 PASS`) — Transaction mượn/trả, tính phạt quá hạn & tồn kho.
- `J12_StaffCrudTest` (`8/8 PASS`) — CRUD `dbo.Users`, bảo vệ Admin cuối cùng & FK.
- `J12_15_AuthReportTest` (`7/7 PASS`) — Đăng nhập, đổi mật khẩu, phân quyền RBAC & đối chiếu số liệu thống kê.

Ảnh minh chứng giao diện lưu trong `docs/demo/` và `LibraryManager/screenshots/`.
