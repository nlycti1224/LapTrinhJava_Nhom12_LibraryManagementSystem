# Hướng dẫn chạy dự án LibraryManager — Java Nhóm 12

## 1. Khởi tạo CSDL SQL Server (`LibraryDB`)
- Mở SQL Server Management Studio (SSMS) và chạy script tạo database `LibraryDB` cùng dữ liệu mẫu (8 bảng: `Users`, `Categories`, `Authors`, `Books`, `Readers`, `BorrowRecords`, `BorrowDetails`, `Fines`).
- Đảm bảo tài khoản mặc định trong `Users` có `admin / 123456` và `thuthu / 123456`.

## 2. Cấu hình kết nối SQL Server
- Bật **TCP/IP** cổng `1433` trong *SQL Server Configuration Manager* và khởi động lại dịch vụ SQL Server.
- Mở `LibraryManager/src/main/java/com/nhom12/library/util/DBConnection.java`, sửa `USER` / `PASS` (mặc định `sa` / `123456`) khớp với SQL Server trên máy.

## 3. Build dự án bằng Maven (NetBeans)
- Mở thư mục `LibraryManager` trong **Apache NetBeans** (yêu cầu **JDK 17+**).
- Chuột phải dự án `LibraryManager` → chọn **Clean and Build** để Maven tự tải `flatlaf` và `mssql-jdbc`.

## 4. Chạy ứng dụng
- Chuột phải `MainFrame.java` (hoặc `LoginFrame.java` sau khi ghép vào `com.nhom12.library.ui`) → chọn **Run File (`Shift + F6`)**.
- Cách lắp thêm phân hệ vào `MainFrame`: dùng `registerPanel(CARD_READERS, new ReaderPanel())` hoặc `registerPanel(CARD_REPORTS, new ReportPanel())` trong `initPanels()`.
