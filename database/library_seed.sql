-- =====================================================================
-- HỆ THỐNG QUẢN LÝ THƯ VIỆN (LibraryDB) - DỮ LIỆU MẪU (SEED)
-- Chạy sau khi đã chạy database/library_schema.sql
-- =====================================================================

USE LibraryDB;
GO

-- 1. Tài khoản (2 tài khoản)
INSERT INTO Users (Username, Password, FullName, Role) VALUES
(N'admin',  N'123456', N'Nguyễn Văn Quản Trị', N'Admin'),
(N'thuthu', N'123456', N'Trần Thị Thủ Thư',    N'Thủ thư');
GO

-- 2. Thể loại sách (5 thể loại)
INSERT INTO Categories (CategoryName, Description) VALUES
(N'Công nghệ thông tin', N'Giáo trình lập trình, cơ sở dữ liệu, thuật toán và kỹ thuật phần mềm'),
(N'Văn học Việt Nam',    N'Tiểu thuyết, truyện ngắn và tác phẩm văn học hiện đại Việt Nam'),
(N'Kinh tế - Quản trị',  N'Sách quản trị kinh doanh, tài chính và kỹ năng làm việc'),
(N'Khoa học - Đời sống', N'Sách khoa học phổ thông, tâm lý học và phát triển bản thân'),
(N'Ngoại ngữ',           N'Sách luyện thi IELTS, TOEIC và giao tiếp tiếng Anh');
GO

-- 3. Tác giả (6 tác giả)
INSERT INTO Authors (AuthorName, Nationality, Biography) VALUES
(N'Nguyễn Nhật Ánh', N'Việt Nam', N'Nhà văn nổi tiếng với các tác phẩm viết cho tuổi học trò'),
(N'Nam Cao',         N'Việt Nam', N'Nhà văn hiện thực xuất sắc của văn học Việt Nam'),
(N'Robert C. Martin',N'Mỹ',       N'Chuyên gia phần mềm, tác giả Clean Code & Clean Architecture'),
(N'Dale Carnegie',   N'Mỹ',       N'Tác giả sách kỹ năng giao tiếp và nghệ thuật sống nổi tiếng'),
(N'Tô Hoài',         N'Việt Nam', N'Nhà văn lớn với tác phẩm Dế Mèn phiêu lưu ký'),
(N'James Clear',     N'Mỹ',       N'Tác giả cuốn sách bán chạy Atomic Habits');
GO

-- 4. Sách (20 đầu sách BK-001 -> BK-020)
INSERT INTO Books (BookCode, Title, CategoryID, AuthorID, Publisher, PublishYear, TotalQty, AvailableQty, Location, Status) VALUES
(N'BK-001', N'Clean Code - Mã nguồn sạch',                1, 3, N'NXB Khoa Học & Kỹ Thuật', 2021, 8,  6,  N'Kệ A1-01', N'Còn sách'),
(N'BK-002', N'Clean Architecture - Kiến trúc phần mềm',   1, 3, N'NXB Khoa Học & Kỹ Thuật', 2022, 6,  5,  N'Kệ A1-02', N'Còn sách'),
(N'BK-003', N'Lập trình Java Swing căn bản và nâng cao',  1, 3, N'NXB Đại Học Quốc Gia',    2023, 10, 8,  N'Kệ A1-03', N'Còn sách'),
(N'BK-004', N'Cơ sở dữ liệu SQL Server thực hành',        1, 3, N'NXB Thông Tin & Truyền Thông', 2022, 7, 6, N'Kệ A1-04', N'Còn sách'),
(N'BK-005', N'Mắt Biếc',                                  2, 1, N'NXB Trẻ',                 2020, 6,  4,  N'Kệ B2-01', N'Còn sách'),
(N'BK-006', N'Tôi thấy hoa vàng trên cỏ xanh',            2, 1, N'NXB Trẻ',                 2020, 5,  5,  N'Kệ B2-02', N'Còn sách'),
(N'BK-007', N'Cho tôi xin một vé đi tuổi thơ',            2, 1, N'NXB Trẻ',                 2019, 4,  3,  N'Kệ B2-03', N'Còn sách'),
(N'BK-008', N'Chí Phèo - Tuyển tập truyện ngắn',          2, 2, N'NXB Văn Học',             2018, 5,  5,  N'Kệ B2-04', N'Còn sách'),
(N'BK-009', N'Lão Hạc',                                   2, 2, N'NXB Văn Học',             2018, 4,  4,  N'Kệ B2-05', N'Còn sách'),
(N'BK-010', N'Dế Mèn phiêu lưu ký',                       2, 5, N'NXB Kim Đồng',            2021, 7,  7,  N'Kệ B2-06', N'Còn sách'),
(N'BK-011', N'Đắc Nhân Tâm',                              3, 4, N'NXB Tổng Hợp TP.HCM',     2021, 9,  7,  N'Kệ C1-01', N'Còn sách'),
(N'BK-012', N'Quẳng gánh lo đi và vui sống',              3, 4, N'NXB Tổng Hợp TP.HCM',     2020, 5,  5,  N'Kệ C1-02', N'Còn sách'),
(N'BK-013', N'Nghệ thuật nói trước công chúng',           3, 4, N'NXB Trẻ',                 2019, 4,  4,  N'Kệ C1-03', N'Còn sách'),
(N'BK-014', N'Thay đổi tí hon - Hiệu quả bất ngờ',        4, 6, N'NXB Thế Giới',            2022, 6,  5,  N'Kệ D1-01', N'Còn sách'),
(N'BK-015', N'Tư duy hệ thống cho người mới',             4, 6, N'NXB Thế Giới',            2023, 3,  0,  N'Kệ D1-02', N'Hết sách'),
(N'BK-016', N'Cấu trúc dữ liệu và Giải thuật với Java',   1, 3, N'NXB Khoa Học & Kỹ Thuật', 2023, 8,  8,  N'Kệ A1-05', N'Còn sách'),
(N'BK-017', N'Giáo trình Ngữ pháp Tiếng Anh cơ bản',      5, 4, N'NXB Đại Học Sư Phạm',     2021, 6,  6,  N'Kệ E1-01', N'Còn sách'),
(N'BK-018', N'Luyện thi TOEIC 650+ thực chiến',           5, 6, N'NXB Tổng Hợp TP.HCM',     2022, 5,  4,  N'Kệ E1-02', N'Còn sách'),
(N'BK-019', N'IELTS Reading & Writing Tips',              5, 6, N'NXB Thế Giới',            2023, 4,  4,  N'Kệ E1-03', N'Còn sách'),
(N'BK-020', N'Cô gái đến từ hôm qua',                     2, 1, N'NXB Trẻ',                 2020, 5,  5,  N'Kệ B2-07', N'Còn sách');
GO

-- 5. Độc giả (10 độc giả DG-001 -> DG-010)
INSERT INTO Readers (CardCode, FullName, Gender, Phone, Email, Address, CardStatus) VALUES
(N'DG-001', N'Nguyễn Minh Anh',  N'Nữ',  N'0912345601', N'minhanh@gmail.com',  N'Thanh Xuân, Hà Nội',    N'Hoạt động'),
(N'DG-002', N'Trần Quốc Bảo',    N'Nam', N'0912345602', N'quocbao@gmail.com',  N'Cầu Giấy, Hà Nội',      N'Hoạt động'),
(N'DG-003', N'Lê Thu Thảo',      N'Nữ',  N'0912345603', N'thuthao@gmail.com',  N'Đống Đa, Hà Nội',       N'Hoạt động'),
(N'DG-004', N'Phạm Hoàng Nam',   N'Nam', N'0912345604', N'hoangnam@gmail.com', N'Hai Bà Trưng, Hà Nội',  N'Hoạt động'),
(N'DG-005', N'Vũ Ngọc Diệp',     N'Nữ',  N'0912345605', N'ngocdiep@gmail.com', N'Hoàng Mai, Hà Nội',     N'Hoạt động'),
(N'DG-006', N'Đỗ Gia Huy',       N'Nam', N'0912345606', N'giahuy@gmail.com',   N'Ba Đình, Hà Nội',       N'Hoạt động'),
(N'DG-007', N'Hoàng Khánh Linh', N'Nữ',  N'0912345607', N'khanhlinh@gmail.com',N'Nam Từ Liêm, Hà Nội',   N'Hoạt động'),
(N'DG-008', N'Bùi Đức Mạnh',     N'Nam', N'0912345608', N'ducmanh@gmail.com',  N'Hà Đông, Hà Nội',       N'Hoạt động'),
(N'DG-009', N'Ngô Hải Yến',      N'Nữ',  N'0912345609', N'haiyen@gmail.com',   N'Long Biên, Hà Nội',     N'Hoạt động'),
(N'DG-010', N'Đặng Tuấn Kiệt',   N'Nam', N'0912345610', N'tuankiet@gmail.com', N'Tây Hồ, Hà Nội',        N'Đã khóa');
GO

-- 6. Phiếu mượn sách (5 phiếu mẫu: Đang mượn, Đã trả, Quá hạn)
INSERT INTO BorrowRecords (ReaderID, UserID, BorrowDate, DueDate, ReturnDate, Status, Note) VALUES
(1, 2, '2026-12-10', '2026-12-24', NULL,         N'Đang mượn', N'Mượn phục vụ học tập'),
(2, 2, '2026-12-01', '2026-12-10', '2026-12-09', N'Đã trả',    N'Trả đúng hạn'),
(3, 2, '2026-11-25', '2026-12-05', '2026-12-08', N'Đã trả',    N'Trả trễ 3 ngày, đã đóng phạt'),
(4, 1, '2026-12-01', '2026-12-12', NULL,         N'Quá hạn',   N'Quá hạn chưa trả sách'),
(5, 2, '2026-12-12', '2026-12-26', NULL,         N'Đang mượn', N'Mượn đọc tham khảo');
GO

-- 7. Chi tiết phiếu mượn (BorrowDetails)
INSERT INTO BorrowDetails (BorrowID, BookID, Quantity, ReturnStatus, ActualReturnDate) VALUES
(1, 1,  1, N'Chưa trả', NULL),
(1, 3,  1, N'Chưa trả', NULL),
(2, 5,  1, N'Đã trả',   '2026-12-09'),
(3, 11, 1, N'Đã trả',   '2026-12-08'),
(4, 15, 2, N'Chưa trả', NULL),
(4, 7,  1, N'Chưa trả', NULL),
(5, 14, 1, N'Chưa trả', NULL),
(5, 18, 1, N'Chưa trả', NULL);
GO

-- 8. Phí phạt quá hạn (2 bản ghi: 1 đã đóng, 1 chưa đóng)
INSERT INTO Fines (BorrowID, ReaderID, OverdueDays, FineAmount, Reason, PaidStatus, PaidAt) VALUES
(3, 3, 3, 15000, N'Trả sách quá hạn 3 ngày (5.000đ/ngày)', N'Đã đóng',   '2026-12-08 15:30:00'),
(4, 4, 5, 25000, N'Quá hạn trả sách 5 ngày (5.000đ/ngày)', N'Chưa đóng', NULL);
GO

-- Kiểm tra nhanh số lượng bản ghi sau khi chạy
SELECT
    (SELECT COUNT(*) FROM Users)         AS SoUsers,
    (SELECT COUNT(*) FROM Categories)    AS SoCategories,
    (SELECT COUNT(*) FROM Authors)       AS SoAuthors,
    (SELECT COUNT(*) FROM Books)         AS SoBooks,
    (SELECT COUNT(*) FROM Readers)       AS SoReaders,
    (SELECT COUNT(*) FROM BorrowRecords) AS SoBorrowRecords,
    (SELECT COUNT(*) FROM BorrowDetails) AS SoBorrowDetails,
    (SELECT COUNT(*) FROM Fines)         AS SoFines;
GO
