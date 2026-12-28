package com.nhom12.library;

import com.nhom12.library.dao.BorrowDAO;
import com.nhom12.library.dao.FineDAO;
import com.nhom12.library.model.Fine;
import com.nhom12.library.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bộ kiểm thử thực tế J12-14 cho luồng Mượn / Trả sách & Phí phạt trên LibraryDB (SQL Server).
 * Tự động dọn dữ liệu test tạm sau khi chạy để giữ nguyên dữ liệu mẫu sạch sẽ.
 */
public class J12_14_BorrowFineTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== BẮT ĐẦU KIỂM THỬ J12-14 TRÊN LIBRARYDB ===");
        BorrowDAO borrowDAO = new BorrowDAO();
        FineDAO fineDAO = new FineDAO();

        int dg001Id = findId("SELECT ReaderID FROM dbo.Readers WHERE CardCode = N'DG-001'");
        int dg004Id = findId("SELECT ReaderID FROM dbo.Readers WHERE CardCode = N'DG-004'");
        int dg010Id = findId("SELECT ReaderID FROM dbo.Readers WHERE CardCode = N'DG-010'");
        int bk001Id = findId("SELECT BookID FROM dbo.Books WHERE BookCode = N'BK-001'");
        int bk015Id = findId("SELECT BookID FROM dbo.Books WHERE BookCode = N'BK-015'");
        int userId = findId("SELECT TOP 1 UserID FROM dbo.Users ORDER BY UserID");

        int initialBk001Qty = queryInt("SELECT AvailableQty FROM dbo.Books WHERE BookID = ?", bk001Id);
        int initialBk015Qty = queryInt("SELECT AvailableQty FROM dbo.Books WHERE BookID = ?", bk015Id);

        // TC1: Mượn hợp lệ DG-001 + BK-001 -> trừ 1; Trả sách -> cộng lại 1
        Integer tempBorrowId1 = null;
        try {
            Map<Integer, Integer> items = new LinkedHashMap<>();
            items.put(bk001Id, 1);
            tempBorrowId1 = borrowDAO.createBorrow(dg001Id, userId, LocalDate.now().plusDays(7), "J12-14 Test TC1", items);
            int afterBorrow = queryInt("SELECT AvailableQty FROM dbo.Books WHERE BookID = ?", bk001Id);
            check("TC1a - Mượn BK-001 trừ AvailableQty đúng 1", afterBorrow == initialBk001Qty - 1,
                    "Mong đợi " + (initialBk001Qty - 1) + ", thực tế " + afterBorrow);

            BorrowDAO.ReturnResult ret = borrowDAO.returnBorrow(tempBorrowId1);
            int afterReturn = queryInt("SELECT AvailableQty FROM dbo.Books WHERE BookID = ?", bk001Id);
            check("TC1b - Trả BK-001 hoàn AvailableQty về ban đầu", afterReturn == initialBk001Qty && ret.overdueDays == 0,
                    "Mong đợi " + initialBk001Qty + " (0 ngày trễ), thực tế " + afterReturn + " (" + ret.overdueDays + " ngày trễ)");
        } finally {
            if (tempBorrowId1 != null) {
                cleanupTempBorrow(tempBorrowId1);
            }
        }

        // TC2: Thẻ DG-010 bị khóa -> phải chặn
        try {
            Map<Integer, Integer> items = new LinkedHashMap<>();
            items.put(bk001Id, 1);
            borrowDAO.createBorrow(dg010Id, userId, LocalDate.now().plusDays(7), "J12-14 Test TC2", items);
            check("TC2 - Chặn thẻ DG-010 bị khóa", false, "Không ném ngoại lệ!");
        } catch (IllegalStateException ex) {
            check("TC2 - Chặn thẻ DG-010 bị khóa", ex.getMessage().contains("khóa"), ex.getMessage());
        }

        // TC3: Sách BK-015 hết tồn kho (AvailableQty = 0) -> phải chặn
        try {
            if (initialBk015Qty != 0) {
                System.out.println("[WARN] BK-015 AvailableQty hiện tại = " + initialBk015Qty);
            }
            Map<Integer, Integer> items = new LinkedHashMap<>();
            items.put(bk015Id, 1);
            borrowDAO.createBorrow(dg001Id, userId, LocalDate.now().plusDays(7), "J12-14 Test TC3", items);
            check("TC3 - Chặn sách BK-015 hết tồn kho", false, "Không ném ngoại lệ!");
        } catch (IllegalStateException ex) {
            check("TC3 - Chặn sách BK-015 hết tồn kho", ex.getMessage().contains("tồn kho"), ex.getMessage());
        }

        // TC4: Hạn trả < Ngày mượn -> phải chặn
        try {
            Map<Integer, Integer> items = new LinkedHashMap<>();
            items.put(bk001Id, 1);
            borrowDAO.createBorrow(dg001Id, userId, LocalDate.now().minusDays(2), "J12-14 Test TC4", items);
            check("TC4 - Chặn DueDate < BorrowDate", false, "Không ném ngoại lệ!");
        } catch (IllegalArgumentException ex) {
            check("TC4 - Chặn DueDate < BorrowDate", ex.getMessage().contains("Hạn trả"), ex.getMessage());
        }

        // TC5: Trả phiếu quá hạn (DG-004, DueDate = hôm nay - 4 ngày) -> sinh Fines 20.000đ -> đóng phạt
        Integer tempOverdueId = null;
        int qtyBeforeTC5 = queryInt("SELECT AvailableQty FROM dbo.Books WHERE BookID = ?", bk001Id);
        try {
            tempOverdueId = createTempOverdueBorrow(dg004Id, userId, bk001Id, LocalDate.now().minusDays(10), LocalDate.now().minusDays(4));
            BorrowDAO.ReturnResult res = borrowDAO.returnBorrow(tempOverdueId);
            BigDecimal expectedFine = new BigDecimal("20000");
            boolean okFine = res.overdueDays == 4 && res.fineAmount.compareTo(expectedFine) == 0;
            check("TC5a - Trả trễ 4 ngày tự sinh Fines 20.000đ", okFine,
                    "overdueDays=" + res.overdueDays + ", fineAmount=" + res.fineAmount);

            List<Fine> unpaid = fineDAO.getFines("Chưa đóng", "DG-004");
            final int targetBorrowId = tempOverdueId;
            Fine created = unpaid.stream().filter(f -> f.getBorrowId() == targetBorrowId).findFirst().orElse(null);
            check("TC5b - Fine xuất hiện với trạng thái Chưa đóng", created != null,
                    created == null ? "Không thấy bản ghi phạt" : "FineID=" + created.getFineId());

            if (created != null) {
                boolean paid = fineDAO.markFinePaid(created.getFineId());
                check("TC5c - Xác nhận đóng phạt cập nhật Đã đóng", paid, "FineID=" + created.getFineId());
            }

            // Đảm bảo tồn kho BK-001 không vượt quá ban đầu
            int qtyAfterTC5 = queryInt("SELECT AvailableQty FROM dbo.Books WHERE BookID = ?", bk001Id);
            check("TC5d - Không cộng vượt tồn kho sau khi trả", qtyAfterTC5 == qtyBeforeTC5,
                    "Mong đợi " + qtyBeforeTC5 + ", thực tế " + qtyAfterTC5);
        } finally {
            if (tempOverdueId != null) {
                cleanupTempBorrow(tempOverdueId);
            }
        }

        // TC6: Không cho trả lại phiếu đã trả
        Integer tempBorrowId6 = null;
        try {
            Map<Integer, Integer> items = new LinkedHashMap<>();
            items.put(bk001Id, 1);
            tempBorrowId6 = borrowDAO.createBorrow(dg001Id, userId, LocalDate.now().plusDays(5), "J12-14 Test TC6", items);
            borrowDAO.returnBorrow(tempBorrowId6);
            try {
                borrowDAO.returnBorrow(tempBorrowId6);
                check("TC6 - Chặn trả lại phiếu đã trả", false, "Không ném ngoại lệ!");
            } catch (IllegalStateException ex) {
                check("TC6 - Chặn trả lại phiếu đã trả", ex.getMessage().contains("đã được trả"), ex.getMessage());
            }
        } finally {
            if (tempBorrowId6 != null) {
                cleanupTempBorrow(tempBorrowId6);
            }
        }

        System.out.println("=== KẾT QUẢ: PASS=" + passed + ", FAIL=" + failed + " ===");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            passed++;
            System.out.println("[PASS] " + name + " | " + detail);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + " | " + detail);
        }
    }

    private static int findId(String sql) throws Exception {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                throw new IllegalStateException("Không tìm thấy dữ liệu seed cho: " + sql);
            }
            return rs.getInt(1);
        }
    }

    private static int queryInt(String sql, int param) throws Exception {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static int createTempOverdueBorrow(int readerId, int userId, int bookId, LocalDate borrowDate, LocalDate dueDate) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            int borrowId;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO dbo.BorrowRecords (ReaderID, UserID, BorrowDate, DueDate, ReturnDate, Status, Note) "
                  + "VALUES (?, ?, ?, ?, NULL, N'Đang mượn', N'J12-14 Test Overdue')",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, readerId);
                ps.setInt(2, userId);
                ps.setDate(3, Date.valueOf(borrowDate));
                ps.setDate(4, Date.valueOf(dueDate));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    borrowId = keys.getInt(1);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO dbo.BorrowDetails (BorrowID, BookID, Quantity, ReturnStatus, ActualReturnDate) "
                  + "VALUES (?, ?, 1, N'Chưa trả', NULL)")) {
                ps.setInt(1, borrowId);
                ps.setInt(2, bookId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE dbo.Books SET AvailableQty = AvailableQty - 1 WHERE BookID = ?")) {
                ps.setInt(1, bookId);
                ps.executeUpdate();
            }
            conn.commit();
            return borrowId;
        }
    }

    private static void cleanupTempBorrow(int borrowId) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM dbo.Fines WHERE BorrowID = ?")) {
                ps.setInt(1, borrowId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM dbo.BorrowDetails WHERE BorrowID = ?")) {
                ps.setInt(1, borrowId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM dbo.BorrowRecords WHERE BorrowID = ?")) {
                ps.setInt(1, borrowId);
                ps.executeUpdate();
            }
        }
    }
}
