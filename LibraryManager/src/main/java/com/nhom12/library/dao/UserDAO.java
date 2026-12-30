package com.nhom12.library.dao;

import com.nhom12.library.model.User;
import com.nhom12.library.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác CRUD bảng dbo.Users trong LibraryDB (Nhân viên & Tài khoản hệ thống).
 */
public class UserDAO {

    public static class ForeignKeyException extends Exception {
        public ForeignKeyException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public List<User> getAll() throws Exception {
        String sql = "SELECT UserID, Username, Password, FullName, Role FROM dbo.Users ORDER BY UserID";
        List<User> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        }
        return list;
    }

    public List<User> search(String keyword) throws Exception {
        String q = safeTrim(keyword);
        if (q.isEmpty()) {
            return getAll();
        }
        String sql = "SELECT UserID, Username, Password, FullName, Role FROM dbo.Users "
                + "WHERE Username LIKE ? ESCAPE '!' OR FullName LIKE ? ESCAPE '!' OR Role LIKE ? ESCAPE '!' "
                + "ORDER BY UserID";
        String pattern = "%" + escapeLike(q) + "%";
        List<User> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, pattern);
            ps.setNString(2, pattern);
            ps.setNString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapUser(rs));
                }
            }
        }
        return list;
    }

    public boolean existsUsername(String username, int excludeUserId) throws Exception {
        String u = safeTrim(username);
        if (u.isEmpty()) {
            return false;
        }
        String sql = excludeUserId > 0
                ? "SELECT 1 FROM dbo.Users WHERE Username = ? AND UserID <> ?"
                : "SELECT 1 FROM dbo.Users WHERE Username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, u);
            if (excludeUserId > 0) {
                ps.setInt(2, excludeUserId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insert(User u) throws Exception {
        validate(u, false);
        String sql = "INSERT INTO dbo.Users (Username, Password, FullName, Role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setNString(1, safeTrim(u.getUsername()));
            ps.setNString(2, safeTrim(u.getPassword()));
            ps.setNString(3, safeTrim(u.getFullName()));
            ps.setNString(4, normalizeRole(u.getRole()));
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        u.setUserId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean update(User u) throws Exception {
        validate(u, true);
        String pwd = safeTrim(u.getPassword());
        if (pwd.isEmpty()) {
            String sql = "UPDATE dbo.Users SET Username = ?, FullName = ?, Role = ? WHERE UserID = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, safeTrim(u.getUsername()));
                ps.setNString(2, safeTrim(u.getFullName()));
                ps.setNString(3, normalizeRole(u.getRole()));
                ps.setInt(4, u.getUserId());
                return ps.executeUpdate() > 0;
            }
        } else {
            String sql = "UPDATE dbo.Users SET Username = ?, Password = ?, FullName = ?, Role = ? WHERE UserID = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setNString(1, safeTrim(u.getUsername()));
                ps.setNString(2, pwd);
                ps.setNString(3, safeTrim(u.getFullName()));
                ps.setNString(4, normalizeRole(u.getRole()));
                ps.setInt(5, u.getUserId());
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean delete(int userId) throws Exception {
        if (isLastAdmin(userId)) {
            throw new IllegalStateException("Không thể xóa tài khoản Admin cuối cùng của hệ thống.");
        }
        String sql = "DELETE FROM dbo.Users WHERE UserID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 547 || "23000".equals(ex.getSQLState())) {
                throw new ForeignKeyException(
                        "Nhân viên đã lập phiếu mượn trong BorrowRecords nên không thể xóa cứng.", ex
                );
            }
            throw ex;
        }
    }

    private boolean isLastAdmin(int userId) throws Exception {
        String sql = "SELECT Role, (SELECT COUNT(*) FROM dbo.Users WHERE Role = N'Admin') AS AdminCount "
                + "FROM dbo.Users WHERE UserID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "Admin".equals(rs.getString("Role")) && rs.getInt("AdminCount") <= 1;
                }
            }
        }
        return false;
    }

    private void validate(User u, boolean isUpdate) throws Exception {
        if (u == null) {
            throw new IllegalArgumentException("Thông tin nhân viên không hợp lệ.");
        }
        String username = safeTrim(u.getUsername());
        String password = safeTrim(u.getPassword());
        String fullName = safeTrim(u.getFullName());
        if (username.isEmpty() || fullName.isEmpty()) {
            throw new IllegalArgumentException("Tên đăng nhập và Họ tên không được để trống.");
        }
        if (username.length() > 50 || fullName.length() > 100 || password.length() > 100) {
            throw new IllegalArgumentException("Độ dài vượt giới hạn (Username ≤ 50, Họ tên/Mật khẩu ≤ 100).");
        }
        if (!isUpdate && password.isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống khi thêm nhân viên mới.");
        }
        if (existsUsername(username, isUpdate ? u.getUserId() : -1)) {
            throw new IllegalArgumentException("Tên đăng nhập " + username + " đã tồn tại.");
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("UserID"),
                rs.getString("Username"),
                rs.getString("Password"),
                rs.getString("FullName"),
                rs.getString("Role"),
                "Hoạt động"
        );
    }

    private static String normalizeRole(String role) {
        return "Admin".equals(safeTrim(role)) ? "Admin" : "Thủ thư";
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
}
