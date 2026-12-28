package com.nhom12.library.dao;

import com.nhom12.library.model.Book;
import com.nhom12.library.model.BorrowDetail;
import com.nhom12.library.model.BorrowRecord;
import com.nhom12.library.model.Reader;
import com.nhom12.library.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DAO xử lý nghiệp vụ Mượn / Trả sách trên LibraryDB (Quest J12-09).
 * Sử dụng SQL Transaction để đảm bảo đồng bộ BorrowRecords, BorrowDetails, Books và Fines.
 */
public class BorrowDAO {

    public static final BigDecimal FINE_PER_DAY = new BigDecimal("5000");

    public static class ReturnResult {
        public final long overdueDays;
        public final BigDecimal fineAmount;

        public ReturnResult(long overdueDays, BigDecimal fineAmount) {
            this.overdueDays = overdueDays;
            this.fineAmount = fineAmount;
        }
    }

    public List<Reader> getAllReaders() throws Exception {
        List<Reader> list = new ArrayList<>();
        String sql = "SELECT ReaderID, CardCode, FullName, Gender, Phone, Email, Address, CardStatus, CreatedAt "
                   + "FROM dbo.Readers ORDER BY CardCode";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("CreatedAt");
                list.add(new Reader(
                        rs.getInt("ReaderID"),
                        rs.getString("CardCode"),
                        rs.getString("FullName"),
                        rs.getString("Gender"),
                        rs.getString("Phone"),
                        rs.getString("Email"),
                        rs.getString("Address"),
                        rs.getString("CardStatus"),
                        ts == null ? null : ts.toLocalDateTime()
                ));
            }
        }
        return list;
    }

    public List<Book> getAvailableBooks() throws Exception {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT BookID, BookCode, Title, CategoryID, AuthorID, Publisher, PublishYear, "
                   + "TotalQty, AvailableQty, Location, Status "
                   + "FROM dbo.Books WHERE AvailableQty > 0 ORDER BY BookCode";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Book(
                        rs.getInt("BookID"),
                        rs.getString("BookCode"),
                        rs.getString("Title"),
                        rs.getInt("CategoryID"),
                        rs.getInt("AuthorID"),
                        rs.getString("Publisher"),
                        rs.getInt("PublishYear"),
                        rs.getInt("TotalQty"),
                        rs.getInt("AvailableQty"),
                        rs.getString("Location"),
                        rs.getString("Status")
                ));
            }
        }
        return list;
    }

    public List<BorrowRecord> getBorrowRecords(String statusFilter, String keyword) throws Exception {
        List<BorrowRecord> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT br.BorrowID, br.ReaderID, br.UserID, br.BorrowDate, br.DueDate, br.ReturnDate, "
              + "br.Status, br.Note, r.CardCode, r.FullName AS ReaderName, u.FullName AS StaffName, "
              + "ISNULL((SELECT SUM(bd.Quantity) FROM dbo.BorrowDetails bd WHERE bd.BorrowID = br.BorrowID), 0) AS TotalBooks "
              + "FROM dbo.BorrowRecords br "
              + "INNER JOIN dbo.Readers r ON br.ReaderID = r.ReaderID "
              + "LEFT JOIN dbo.Users u ON br.UserID = u.UserID "
              + "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (statusFilter != null && !statusFilter.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(statusFilter.trim())) {
            sql.append("AND br.Status = ? ");
            params.add(statusFilter.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sql.append("AND (CAST(br.BorrowID AS NVARCHAR(20)) LIKE ? OR r.CardCode LIKE ? OR r.FullName LIKE ?) ");
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        sql.append("ORDER BY br.BorrowID DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BorrowRecord br = new BorrowRecord();
                    br.setBorrowId(rs.getInt("BorrowID"));
                    br.setReaderId(rs.getInt("ReaderID"));
                    br.setUserId(rs.getInt("UserID"));
                    Date bd = rs.getDate("BorrowDate");
                    Date dd = rs.getDate("DueDate");
                    Date rd = rs.getDate("ReturnDate");
                    br.setBorrowDate(bd == null ? null : bd.toLocalDate());
                    br.setDueDate(dd == null ? null : dd.toLocalDate());
                    br.setReturnDate(rd == null ? null : rd.toLocalDate());
                    br.setStatus(rs.getString("Status"));
                    br.setNote(rs.getString("Note"));
                    br.setReaderCode(rs.getString("CardCode"));
                    br.setReaderName(rs.getString("ReaderName"));
                    br.setStaffName(rs.getString("StaffName"));
                    br.setTotalBooks(rs.getInt("TotalBooks"));
                    list.add(br);
                }
            }
        }
        return list;
    }

    public List<BorrowDetail> getBorrowDetails(int borrowId) throws Exception {
        List<BorrowDetail> list = new ArrayList<>();
        String sql = "SELECT bd.DetailID, bd.BorrowID, bd.BookID, bd.Quantity, bd.ReturnStatus, "
                   + "bd.ActualReturnDate, b.BookCode, b.Title "
                   + "FROM dbo.BorrowDetails bd "
                   + "INNER JOIN dbo.Books b ON bd.BookID = b.BookID "
                   + "WHERE bd.BorrowID = ? ORDER BY bd.DetailID";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, borrowId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BorrowDetail d = new BorrowDetail();
                    d.setDetailId(rs.getInt("DetailID"));
                    d.setBorrowId(rs.getInt("BorrowID"));
                    d.setBookId(rs.getInt("BookID"));
                    d.setQuantity(rs.getInt("Quantity"));
                    d.setReturnStatus(rs.getString("ReturnStatus"));
                    Date ar = rs.getDate("ActualReturnDate");
                    d.setActualReturnDate(ar == null ? null : ar.toLocalDate());
                    d.setBookCode(rs.getString("BookCode"));
                    d.setBookTitle(rs.getString("Title"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    /**
     * Lập phiếu mượn mới bằng SQL Transaction:
     * 1) Kiểm tra thẻ độc giả không bị khóa.
     * 2) Tạo BorrowRecords, lấy BorrowID sinh tự động.
     * 3) Kiểm tra tồn kho, thêm BorrowDetails và trừ AvailableQty trong Books.
     */
    public int createBorrow(int readerId, int userId, LocalDate dueDate, String note,
                            Map<Integer, Integer> bookQuantities) throws Exception {
        if (bookQuantities == null || bookQuantities.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất 1 cuốn sách vào phiếu mượn.");
        }
        if (dueDate == null || dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Hạn trả phải từ ngày hôm nay trở đi.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Kiểm tra trạng thái thẻ độc giả
            String sqlReader = "SELECT CardStatus FROM dbo.Readers WHERE ReaderID = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlReader)) {
                ps.setInt(1, readerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Không tìm thấy độc giả đã chọn.");
                    }
                    String status = rs.getString("CardStatus");
                    if (status != null && (status.equalsIgnoreCase("Đã khóa") || status.equalsIgnoreCase("Khóa"))) {
                        throw new IllegalStateException("Thẻ độc giả đang bị khóa, không thể lập phiếu mượn!");
                    }
                }
            }

            // 2. Tạo phiếu mượn
            int borrowId;
            String sqlInsertRecord = "INSERT INTO dbo.BorrowRecords (ReaderID, UserID, BorrowDate, DueDate, ReturnDate, Status, Note) "
                                   + "VALUES (?, ?, ?, ?, NULL, N'Đang mượn', ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlInsertRecord, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, readerId);
                ps.setInt(2, userId);
                ps.setDate(3, Date.valueOf(LocalDate.now()));
                ps.setDate(4, Date.valueOf(dueDate));
                ps.setString(5, note == null ? "" : note.trim());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new IllegalStateException("Không lấy được mã phiếu mượn mới.");
                    }
                    borrowId = keys.getInt(1);
                }
            }

            // 3. Thêm chi tiết và trừ tồn kho
            String sqlCheckBook = "SELECT Title, AvailableQty FROM dbo.Books WHERE BookID = ?";
            String sqlInsertDetail = "INSERT INTO dbo.BorrowDetails (BorrowID, BookID, Quantity, ReturnStatus, ActualReturnDate) "
                                   + "VALUES (?, ?, ?, N'Chưa trả', NULL)";
            String sqlUpdateBook = "UPDATE dbo.Books "
                                 + "SET AvailableQty = AvailableQty - ?, "
                                 + "Status = CASE WHEN AvailableQty - ? <= 0 THEN N'Hết sách' ELSE N'Còn sách' END "
                                 + "WHERE BookID = ?";

            for (Map.Entry<Integer, Integer> entry : bookQuantities.entrySet()) {
                int bookId = entry.getKey();
                int qty = entry.getValue();
                if (qty <= 0) {
                    throw new IllegalArgumentException("Số lượng mượn phải lớn hơn 0.");
                }

                String title;
                int available;
                try (PreparedStatement ps = conn.prepareStatement(sqlCheckBook)) {
                    ps.setInt(1, bookId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Không tìm thấy sách ID=" + bookId);
                        }
                        title = rs.getString("Title");
                        available = rs.getInt("AvailableQty");
                    }
                }
                if (available < qty) {
                    throw new IllegalStateException("Sách \"" + title + "\" không đủ tồn kho (còn " + available + ", cần " + qty + ").");
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlInsertDetail)) {
                    ps.setInt(1, borrowId);
                    ps.setInt(2, bookId);
                    ps.setInt(3, qty);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateBook)) {
                    ps.setInt(1, qty);
                    ps.setInt(2, qty);
                    ps.setInt(3, bookId);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            return borrowId;
        } catch (Exception ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception ignore) {
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignore) {
                }
            }
        }
    }

    /**
     * Xác nhận trả toàn bộ sách của một phiếu mượn bằng SQL Transaction:
     * - Cập nhật ReturnDate = hôm nay, Status = 'Đã trả'.
     * - Cộng lại AvailableQty trong Books.
     * - Nếu trễ hạn -> tự tạo bản ghi Fines (5.000đ / ngày).
     */
    public ReturnResult returnBorrow(int borrowId) throws Exception {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int readerId;
            LocalDate dueDate;
            String currentStatus;
            String sqlGet = "SELECT ReaderID, DueDate, Status FROM dbo.BorrowRecords WHERE BorrowID = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlGet)) {
                ps.setInt(1, borrowId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Không tìm thấy phiếu mượn #" + borrowId);
                    }
                    readerId = rs.getInt("ReaderID");
                    Date dd = rs.getDate("DueDate");
                    dueDate = dd == null ? LocalDate.now() : dd.toLocalDate();
                    currentStatus = rs.getString("Status");
                }
            }

            if ("Đã trả".equalsIgnoreCase(currentStatus)) {
                throw new IllegalStateException("Phiếu mượn #" + borrowId + " đã được trả trước đó.");
            }

            LocalDate today = LocalDate.now();
            String sqlUpdateRec = "UPDATE dbo.BorrowRecords SET ReturnDate = ?, Status = N'Đã trả' WHERE BorrowID = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateRec)) {
                ps.setDate(1, Date.valueOf(today));
                ps.setInt(2, borrowId);
                ps.executeUpdate();
            }

            // Lấy các dòng chưa trả để hoàn tồn kho
            List<int[]> toRestore = new ArrayList<>();
            String sqlDetails = "SELECT BookID, Quantity FROM dbo.BorrowDetails "
                              + "WHERE BorrowID = ? AND ReturnStatus <> N'Đã trả'";
            try (PreparedStatement ps = conn.prepareStatement(sqlDetails)) {
                ps.setInt(1, borrowId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        toRestore.add(new int[]{rs.getInt("BookID"), rs.getInt("Quantity")});
                    }
                }
            }

            String sqlUpdateDetails = "UPDATE dbo.BorrowDetails "
                                    + "SET ReturnStatus = N'Đã trả', ActualReturnDate = ? "
                                    + "WHERE BorrowID = ? AND ReturnStatus <> N'Đã trả'";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateDetails)) {
                ps.setDate(1, Date.valueOf(today));
                ps.setInt(2, borrowId);
                ps.executeUpdate();
            }

            String sqlRestoreBook = "UPDATE dbo.Books "
                                  + "SET AvailableQty = CASE WHEN AvailableQty + ? > TotalQty THEN TotalQty ELSE AvailableQty + ? END, "
                                  + "Status = N'Còn sách' "
                                  + "WHERE BookID = ?";
            for (int[] item : toRestore) {
                try (PreparedStatement ps = conn.prepareStatement(sqlRestoreBook)) {
                    ps.setInt(1, item[1]);
                    ps.setInt(2, item[1]);
                    ps.setInt(3, item[0]);
                    ps.executeUpdate();
                }
            }

            long overdueDays = Math.max(0L, ChronoUnit.DAYS.between(dueDate, today));
            BigDecimal fineAmount = BigDecimal.ZERO;
            if (overdueDays > 0) {
                fineAmount = FINE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays));
                String reason = "Trả sách quá hạn " + overdueDays + " ngày (5.000đ/ngày)";

                Integer existingFineId = null;
                String existingPaidStatus = null;
                String sqlCheckFine = "SELECT TOP 1 FineID, PaidStatus FROM dbo.Fines WHERE BorrowID = ? ORDER BY FineID DESC";
                try (PreparedStatement ps = conn.prepareStatement(sqlCheckFine)) {
                    ps.setInt(1, borrowId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            existingFineId = rs.getInt("FineID");
                            existingPaidStatus = rs.getString("PaidStatus");
                        }
                    }
                }

                if (existingFineId == null) {
                    String sqlInsertFine = "INSERT INTO dbo.Fines (BorrowID, ReaderID, OverdueDays, FineAmount, Reason, PaidStatus, PaidAt) "
                                         + "VALUES (?, ?, ?, ?, ?, N'Chưa đóng', NULL)";
                    try (PreparedStatement ps = conn.prepareStatement(sqlInsertFine)) {
                        ps.setInt(1, borrowId);
                        ps.setInt(2, readerId);
                        ps.setInt(3, (int) overdueDays);
                        ps.setBigDecimal(4, fineAmount);
                        ps.setString(5, reason);
                        ps.executeUpdate();
                    }
                } else if (!"Đã đóng".equalsIgnoreCase(existingPaidStatus)) {
                    String sqlUpdateFine = "UPDATE dbo.Fines "
                                         + "SET OverdueDays = ?, FineAmount = ?, Reason = ? "
                                         + "WHERE FineID = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sqlUpdateFine)) {
                        ps.setInt(1, (int) overdueDays);
                        ps.setBigDecimal(2, fineAmount);
                        ps.setString(3, reason);
                        ps.setInt(4, existingFineId);
                        ps.executeUpdate();
                    }
                }
            }

            conn.commit();
            return new ReturnResult(overdueDays, fineAmount);
        } catch (Exception ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception ignore) {
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignore) {
                }
            }
        }
    }
}
