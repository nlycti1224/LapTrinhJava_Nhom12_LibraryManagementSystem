package com.nhom12.library.dao;

import com.nhom12.library.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Truy vấn tổng hợp cho màn hình Thống kê & Báo cáo (Quest J12-10). */
public class ReportDAO {

    public static class Summary {
        public int totalTitles;          // số đầu sách
        public int borrowing;            // số phiếu chưa trả (gồm cả quá hạn)
        public int borrowingBooks;       // số cuốn đang nằm ngoài thư viện
        public int overdue;              // số phiếu quá hạn tính đến hôm nay
        public BigDecimal collectedFine; // tiền phạt đã thu trong khoảng ngày
    }

    public Summary getSummary() throws Exception {
        LocalDate today = LocalDate.now();
        return getSummary(today.withDayOfYear(1), today);
    }

    public Summary getSummary(LocalDate from, LocalDate to) throws Exception {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM dbo.Books) AS TotalTitles, "
                + "(SELECT COUNT(*) FROM dbo.BorrowRecords WHERE ReturnDate IS NULL) AS Borrowing, "
                + "(SELECT ISNULL(SUM(bd.Quantity), 0) FROM dbo.BorrowDetails bd "
                + "   INNER JOIN dbo.BorrowRecords br ON br.BorrowID = bd.BorrowID "
                + "   WHERE br.ReturnDate IS NULL AND bd.ReturnStatus = N'Chưa trả') AS BorrowingBooks, "
                + "(SELECT COUNT(*) FROM dbo.BorrowRecords WHERE ReturnDate IS NULL AND DueDate < ?) AS Overdue, "
                + "(SELECT ISNULL(SUM(FineAmount), 0) FROM dbo.Fines "
                + "   WHERE PaidStatus = N'Đã đóng' AND PaidAt >= ? AND PaidAt < ?) AS CollectedFine";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(LocalDate.now()));
            // PaidAt có cả giờ: lấy từ 00:00 ngày "from" đến trước 00:00 ngày sau "to"
            ps.setTimestamp(2, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(3, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                Summary s = new Summary();
                s.totalTitles = rs.getInt("TotalTitles");
                s.borrowing = rs.getInt("Borrowing");
                s.borrowingBooks = rs.getInt("BorrowingBooks");
                s.overdue = rs.getInt("Overdue");
                s.collectedFine = rs.getBigDecimal("CollectedFine");
                return s;
            }
        }
    }

    /** 5 đầu sách được mượn nhiều nhất, tính theo ngày lập phiếu trong khoảng [from, to]. */
    public List<Object[]> getTopBooks(LocalDate from, LocalDate to) throws Exception {
        String sql = "SELECT TOP 5 b.BookCode, b.Title, SUM(bd.Quantity) AS BorrowCount "
                + "FROM dbo.BorrowDetails bd "
                + "INNER JOIN dbo.BorrowRecords br ON br.BorrowID = bd.BorrowID "
                + "INNER JOIN dbo.Books b ON b.BookID = bd.BookID "
                + "WHERE br.BorrowDate BETWEEN ? AND ? "
                + "GROUP BY b.BookID, b.BookCode, b.Title "
                + "ORDER BY SUM(bd.Quantity) DESC, b.BookCode";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{rows.size() + 1, rs.getString("BookCode"),
                            rs.getString("Title"), rs.getInt("BorrowCount")});
                }
            }
        }
        return rows;
    }

    public List<Object[]> getOverdueList() throws Exception {
        return getOverdueList(LocalDate.of(2000, 1, 1), LocalDate.now());
    }

    /** Phiếu chưa trả đã quá hạn, có hạn trả nằm trong khoảng [from, to]. */
    public List<Object[]> getOverdueList(LocalDate from, LocalDate to) throws Exception {
        String sql = "SELECT br.BorrowID, r.CardCode, r.FullName, r.Phone, br.DueDate "
                + "FROM dbo.BorrowRecords br "
                + "INNER JOIN dbo.Readers r ON r.ReaderID = br.ReaderID "
                + "WHERE br.ReturnDate IS NULL AND br.DueDate < ? AND br.DueDate BETWEEN ? AND ? "
                + "ORDER BY br.DueDate, br.BorrowID";
        LocalDate today = LocalDate.now();
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(today));
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate due = rs.getDate("DueDate").toLocalDate();
                    rows.add(new Object[]{rs.getInt("BorrowID"), rs.getString("CardCode"),
                            rs.getString("FullName"), rs.getString("Phone"), due,
                            ChronoUnit.DAYS.between(due, today)});
                }
            }
        }
        return rows;
    }
}
