package com.nhom12.library.dao;

import com.nhom12.library.model.Reader;
import com.nhom12.library.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác bảng dbo.Readers trong LibraryDB (đã sửa package, throws Exception, Unicode và SQL JOIN).
 */
public class ReaderDAO {

    public static class ForeignKeyException extends Exception {
        public ForeignKeyException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public List<Reader> getAll() throws Exception {
        String sql = "SELECT ReaderID, CardCode, FullName, Gender, Phone, Email, Address, CardStatus, CreatedAt "
                + "FROM dbo.Readers ORDER BY ReaderID DESC";
        List<Reader> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapReader(rs));
            }
        }
        return list;
    }

    public List<Reader> search(String keyword) throws Exception {
        String q = safeTrim(keyword);
        if (q.isEmpty()) {
            return getAll();
        }
        String sql = "SELECT ReaderID, CardCode, FullName, Gender, Phone, Email, Address, CardStatus, CreatedAt "
                + "FROM dbo.Readers "
                + "WHERE CardCode LIKE ? ESCAPE '!' OR FullName LIKE ? ESCAPE '!' OR ISNULL(Phone, N'') LIKE ? ESCAPE '!' "
                + "ORDER BY ReaderID DESC";
        String pattern = "%" + escapeLike(q) + "%";
        List<Reader> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            ps.setNString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapReader(rs));
                }
            }
        }
        return list;
    }

    public boolean existsCardCode(String cardCode) throws Exception {
        return existsCardCode(cardCode, -1);
    }

    public boolean existsCardCode(String cardCode, int excludeReaderId) throws Exception {
        String code = safeTrim(cardCode);
        if (code.isEmpty()) {
            return false;
        }
        String sql = excludeReaderId > 0
                ? "SELECT 1 FROM dbo.Readers WHERE CardCode = ? AND ReaderID <> ?"
                : "SELECT 1 FROM dbo.Readers WHERE CardCode = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, code);
            if (excludeReaderId > 0) {
                ps.setInt(2, excludeReaderId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(Reader r) throws Exception {
        validate(r, false);
        String sql = "INSERT INTO dbo.Readers (CardCode, FullName, Gender, Phone, Email, Address, CardStatus, CreatedAt) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, GETDATE())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setNString(1, safeTrim(r.getCardCode()));
            ps.setNString(2, safeTrim(r.getFullName()));
            ps.setNString(3, normalizeGender(r.getGender()));
            ps.setNString(4, safeTrim(r.getPhone()));
            ps.setNString(5, safeTrim(r.getEmail()));
            ps.setNString(6, safeTrim(r.getAddress()));
            ps.setNString(7, normalizeStatus(r.getCardStatus()));

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        r.setReaderId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean update(Reader r) throws Exception {
        validate(r, true);
        String sql = "UPDATE dbo.Readers SET CardCode = ?, FullName = ?, Gender = ?, Phone = ?, "
                + "Email = ?, Address = ?, CardStatus = ? WHERE ReaderID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, safeTrim(r.getCardCode()));
            ps.setNString(2, safeTrim(r.getFullName()));
            ps.setNString(3, normalizeGender(r.getGender()));
            ps.setNString(4, safeTrim(r.getPhone()));
            ps.setNString(5, safeTrim(r.getEmail()));
            ps.setNString(6, safeTrim(r.getAddress()));
            ps.setNString(7, normalizeStatus(r.getCardStatus()));
            ps.setInt(8, r.getReaderId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateCardStatus(int readerId, String status) throws Exception {
        String normalized = normalizeStatus(status);
        String sql = "UPDATE dbo.Readers SET CardStatus = ? WHERE ReaderID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, normalized);
            ps.setInt(2, readerId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int readerId) throws Exception {
        String sql = "DELETE FROM dbo.Readers WHERE ReaderID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, readerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 547 || "23000".equals(ex.getSQLState())) {
                throw new ForeignKeyException(
                        "Độc giả đang có phiếu mượn trong BorrowRecords nên không thể xóa cứng. "
                                + "Bạn có muốn chuyển thẻ sang trạng thái 'Đã khóa' không?",
                        ex
                );
            }
            throw ex;
        }
    }

    public List<Object[]> getBorrowHistoryByReaderId(int readerId) throws Exception {
        String sql = "SELECT b.BookCode, b.Title, br.BorrowDate, br.DueDate, "
                + "ISNULL(bd.ActualReturnDate, br.ReturnDate) AS ReturnDate, "
                + "CASE WHEN bd.ReturnStatus = N'Chưa trả' AND br.DueDate < CAST(GETDATE() AS DATE) "
                + "     THEN N'Quá hạn' ELSE bd.ReturnStatus END AS Status "
                + "FROM dbo.BorrowRecords br "
                + "JOIN dbo.BorrowDetails bd ON br.BorrowID = bd.BorrowID "
                + "JOIN dbo.Books b ON bd.BookID = b.BookID "
                + "WHERE br.ReaderID = ? "
                + "ORDER BY br.BorrowDate DESC, br.BorrowID DESC";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, readerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getString("BookCode"),
                            rs.getString("Title"),
                            rs.getDate("BorrowDate"),
                            rs.getDate("DueDate"),
                            rs.getDate("ReturnDate"),
                            rs.getString("Status")
                    });
                }
            }
        }
        return rows;
    }

    private void validate(Reader r, boolean isUpdate) throws Exception {
        if (r == null) {
            throw new IllegalArgumentException("Thông tin độc giả không hợp lệ.");
        }
        String code = safeTrim(r.getCardCode());
        String name = safeTrim(r.getFullName());
        String phone = safeTrim(r.getPhone());
        String email = safeTrim(r.getEmail());

        if (code.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException("Mã thẻ và Họ tên không được để trống.");
        }
        if (code.length() > 20 || name.length() > 120) {
            throw new IllegalArgumentException("Mã thẻ tối đa 20 ký tự, họ tên tối đa 120 ký tự.");
        }
        if (!phone.isEmpty() && !phone.matches("\\d{10}")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm đúng 10 chữ số.");
        }
        if (!email.isEmpty() && !email.contains("@")) {
            throw new IllegalArgumentException("Email không hợp lệ (cần có ký tự @).");
        }
        if (existsCardCode(code, isUpdate ? r.getReaderId() : -1)) {
            throw new IllegalArgumentException("Mã thẻ " + code + " đã tồn tại.");
        }
    }

    private Reader mapReader(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("CreatedAt");
        LocalDateTime createdAt = (ts != null) ? ts.toLocalDateTime() : null;
        return new Reader(
                rs.getInt("ReaderID"),
                rs.getString("CardCode"),
                rs.getString("FullName"),
                rs.getString("Gender"),
                rs.getString("Phone"),
                rs.getString("Email"),
                rs.getString("Address"),
                rs.getString("CardStatus"),
                createdAt
        );
    }

    private static String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    private static String escapeLike(String s) {
        return s.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_")
                .replace("[", "![");
    }

    private static String normalizeGender(String g) {
        String s = safeTrim(g);
        if ("Nữ".equals(s) || "Khác".equals(s)) {
            return s;
        }
        return "Nam";
    }

    private static String normalizeStatus(String status) {
        String s = safeTrim(status);
        if ("Đã khóa".equals(s) || "Hết hạn".equals(s)) {
            return s;
        }
        return "Hoạt động";
    }
}
