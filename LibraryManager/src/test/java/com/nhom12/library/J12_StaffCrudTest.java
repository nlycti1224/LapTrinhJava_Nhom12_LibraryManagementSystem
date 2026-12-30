package com.nhom12.library;

import com.nhom12.library.dao.UserDAO;
import com.nhom12.library.model.User;
import com.nhom12.library.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

/**
 * Kiểm thử thực tế CRUD Nhân viên & Tài khoản (dbo.Users) trên LibraryDB (SQL Server).
 * Tự động dọn dữ liệu test tạm sau khi chạy.
 */
public class J12_StaffCrudTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== BẮT ĐẦU KIỂM THỬ CRUD NHÂN VIÊN (Users) ===");
        UserDAO dao = new UserDAO();

        List<User> all = dao.getAll();
        List<User> admins = dao.search("admin");
        check("TC1 - Tải danh sách & tìm admin", !all.isEmpty() && !admins.isEmpty(),
                "all=" + all.size() + ", admins=" + admins.size());

        String tmpUser = "test_staff_99";
        Integer tmpId = null;
        try {
            User u = new User(0, tmpUser, "pass123", "Nhân viên Test", "Thủ thư", "Hoạt động");
            boolean inserted = dao.insert(u);
            tmpId = u.getUserId();
            check("TC2a - Thêm nhân viên mới thành công", inserted && tmpId > 0, "UserID=" + tmpId);

            try {
                dao.insert(new User(0, tmpUser, "pass456", "Trùng TK", "Thủ thư", "Hoạt động"));
                check("TC2b - Chặn trùng Username", false, "Không ném ngoại lệ!");
            } catch (IllegalArgumentException ex) {
                check("TC2b - Chặn trùng Username", ex.getMessage().contains("đã tồn tại"), ex.getMessage());
            }

            try {
                dao.insert(new User(0, "test_no_pwd", "", "Thiếu MK", "Thủ thư", "Hoạt động"));
                check("TC2c - Chặn mật khẩu rỗng khi thêm mới", false, "Không ném ngoại lệ!");
            } catch (IllegalArgumentException ex) {
                check("TC2c - Chặn mật khẩu rỗng khi thêm mới", ex.getMessage().contains("Mật khẩu"), ex.getMessage());
            }

            u.setFullName("Nhân viên Test (Đã sửa)");
            u.setPassword("");
            boolean updKeepPwd = dao.update(u);
            String pwdAfterKeep = queryPwd(tmpId);
            check("TC3a - Sửa họ tên giữ nguyên mật khẩu khi để trống", updKeepPwd && "pass123".equals(pwdAfterKeep),
                    "pwd=" + pwdAfterKeep);

            u.setPassword("newpass999");
            boolean updNewPwd = dao.update(u);
            String pwdAfterNew = queryPwd(tmpId);
            check("TC3b - Đổi mật khẩu khi nhập giá trị mới", updNewPwd && "newpass999".equals(pwdAfterNew),
                    "pwd=" + pwdAfterNew);

            int usedUserId = findInt("SELECT TOP 1 UserID FROM dbo.BorrowRecords ORDER BY BorrowID");
            try {
                dao.delete(usedUserId);
                check("TC4a - Chặn xóa nhân viên đã lập phiếu mượn (FK)", false, "Không ném ngoại lệ!");
            } catch (IllegalStateException | UserDAO.ForeignKeyException ex) {
                check("TC4a - Chặn xóa nhân viên đã lập phiếu mượn (FK)", true, ex.getMessage());
            }

            boolean delOk = dao.delete(tmpId);
            check("TC4b - Xóa nhân viên tạm thành công", delOk && !dao.existsUsername(tmpUser, -1), "UserID=" + tmpId);
            tmpId = null;
        } finally {
            if (tmpId != null) {
                try (Connection c = DBConnection.getConnection();
                     PreparedStatement ps = c.prepareStatement("DELETE FROM dbo.Users WHERE UserID = ?")) {
                    ps.setInt(1, tmpId);
                    ps.executeUpdate();
                }
            }
        }

        System.out.println("=== KẾT QUẢ CRUD USERS: PASS=" + passed + ", FAIL=" + failed + " ===");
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

    private static String queryPwd(int id) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT Password FROM dbo.Users WHERE UserID = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private static int findInt(String sql) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
