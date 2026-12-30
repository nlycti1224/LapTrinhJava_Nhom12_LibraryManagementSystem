package com.nhom12.library.dao;

import com.nhom12.library.model.User;
import com.nhom12.library.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** Đăng nhập và đổi mật khẩu trên bảng dbo.Users (Quest J12-10). */
public class AuthDAO {

    /** Trả về User nếu đúng tài khoản và mật khẩu, ngược lại trả về null. */
    public User login(String username, String password) throws Exception {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT UserID, Username, Password, FullName, Role FROM dbo.Users WHERE Username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                // So mật khẩu bằng Java vì SQL Server mặc định không phân biệt chữ hoa/thường.
                // trim() giống UserDAO, nơi mật khẩu được cắt khoảng trắng trước khi lưu.
                if (rs.next() && password.trim().equals(rs.getString("Password"))) {
                    return new User(
                            rs.getInt("UserID"),
                            rs.getString("Username"),
                            null, // không giữ mật khẩu trong phiên đăng nhập
                            rs.getString("FullName"),
                            rs.getString("Role"),
                            "Hoạt động");
                }
            }
        }
        return null;
    }

    public boolean changePassword(int userId, String newPass) throws Exception {
        String pwd = newPass == null ? "" : newPass.trim();
        if (pwd.isEmpty() || pwd.length() > 100) {
            throw new IllegalArgumentException("Mật khẩu mới phải có từ 1 đến 100 ký tự.");
        }
        String sql = "UPDATE dbo.Users SET Password = ? WHERE UserID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, pwd);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }
}
