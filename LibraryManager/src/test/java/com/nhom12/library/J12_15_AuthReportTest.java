package com.nhom12.library;

import com.formdev.flatlaf.FlatLightLaf;
import com.nhom12.library.dao.AuthDAO;
import com.nhom12.library.dao.ReportDAO;
import com.nhom12.library.dao.UserDAO;
import com.nhom12.library.model.User;
import com.nhom12.library.ui.LoginFrame;
import com.nhom12.library.ui.MainFrame;
import com.nhom12.library.ui.ReportPanel;
import com.nhom12.library.util.DBConnection;

import javax.swing.SwingUtilities;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

/**
 * Kiểm thử độc lập luồng Đăng nhập, Đổi mật khẩu, Phân quyền Admin/Thủ thư
 * & Báo cáo Thống kê (Quest J12-15) trực tiếp trên SQL Server LibraryDB.
 */
public class J12_15_AuthReportTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== BẮT ĐẦU KIỂM THỬ J12-15 (AUTH + RBAC + REPORT) ===");
        AuthDAO authDAO = new AuthDAO();
        ReportDAO reportDAO = new ReportDAO();
        UserDAO userDAO = new UserDAO();

        // TC1: Đăng nhập đúng tài khoản Admin và Thủ thư có sẵn trong LibraryDB
        String[] adminCred = findCredentialByRole("Admin");
        String[] libCred = findCredentialByRole("Thủ thư");
        User loggedAdmin = adminCred != null ? authDAO.login(adminCred[0], adminCred[1]) : null;
        User loggedLib = libCred != null ? authDAO.login(libCred[0], libCred[1]) : null;
        boolean tc1 = loggedAdmin != null
                && "Admin".equalsIgnoreCase(loggedAdmin.getRole())
                && loggedAdmin.getPassword() == null
                && loggedLib != null
                && "Thủ thư".equalsIgnoreCase(loggedLib.getRole())
                && loggedLib.getPassword() == null;
        check("TC1 - AuthDAO.login đúng tài khoản Admin & Thủ thư (ẩn password)", tc1,
                "admin=" + (loggedAdmin != null ? loggedAdmin.getUsername() : "null")
                        + ", thuthu=" + (loggedLib != null ? loggedLib.getUsername() : "null"));

        // TC2: Từ chối sai mật khẩu, sai hoa/thường, không tồn tại, rỗng
        boolean wrongPwd = authDAO.login(adminCred[0], adminCred[1] + "_wrong") == null;
        boolean wrongCase = authDAO.login(adminCred[0], toggleCase(adminCred[1])) == null
                || adminCred[1].equals(toggleCase(adminCred[1]));
        boolean notExist = authDAO.login("khong_ton_tai_999", "123456") == null;
        boolean emptyCred = authDAO.login("", "") == null && authDAO.login(adminCred[0], "   ") == null;
        check("TC2 - AuthDAO.login từ chối sai MK / hoa-thường / không tồn tại / rỗng",
                wrongPwd && wrongCase && notExist && emptyCred,
                "wrongPwd=" + wrongPwd + ", wrongCase=" + wrongCase + ", notExist=" + notExist + ", empty=" + emptyCred);

        // TC3: Đổi mật khẩu trên tài khoản tạm
        String tmpUser = "test_auth_j12_15";
        Integer tmpId = null;
        try {
            User tmp = new User(0, tmpUser, "OldPass123", "Test Auth J12-15", "Thủ thư", "Hoạt động");
            userDAO.insert(tmp);
            tmpId = tmp.getUserId();

            boolean changed = authDAO.changePassword(tmpId, "NewPass456");
            boolean oldRejected = authDAO.login(tmpUser, "OldPass123") == null;
            boolean newAccepted = authDAO.login(tmpUser, "NewPass456") != null;
            boolean blankBlocked = false;
            try {
                authDAO.changePassword(tmpId, "   ");
            } catch (IllegalArgumentException ex) {
                blankBlocked = true;
            }
            check("TC3 - AuthDAO.changePassword & validate mật khẩu rỗng",
                    changed && oldRejected && newAccepted && blankBlocked,
                    "changed=" + changed + ", oldRej=" + oldRejected + ", newAcc=" + newAccepted + ", blankBlk=" + blankBlocked);
        } finally {
            if (tmpId != null) {
                try (Connection c = DBConnection.getConnection();
                     PreparedStatement ps = c.prepareStatement("DELETE FROM dbo.Users WHERE UserID = ?")) {
                    ps.setInt(1, tmpId);
                    ps.executeUpdate();
                }
            }
        }

        // TC4: Phân quyền MainFrame (Admin thấy Nhân viên & Tài khoản, Thủ thư bị ẩn)
        final boolean[] rbacResult = new boolean[2];
        SwingUtilities.invokeAndWait(() -> {
            FlatLightLaf.setup();
            MainFrame mf = new MainFrame();
            mf.applySession(loggedAdmin);
            rbacResult[0] = mf.isStaffMenuVisible();
            mf.applySession(loggedLib);
            rbacResult[1] = !mf.isStaffMenuVisible();
            mf.dispose();
        });
        check("TC4 - Phân quyền MainFrame (Admin hiện menu Nhân viên, Thủ thư ẩn)",
                rbacResult[0] && rbacResult[1],
                "adminVisible=" + rbacResult[0] + ", libHidden=" + rbacResult[1]);

        // TC5: ReportDAO.getSummary(from, to) khớp SQL trực tiếp
        LocalDate from = LocalDate.of(2020, 1, 1);
        LocalDate to = LocalDate.now().plusYears(1);
        ReportDAO.Summary s = reportDAO.getSummary(from, to);
        int sqlTitles = queryInt("SELECT COUNT(*) FROM dbo.Books");
        int sqlBorrowing = queryInt("SELECT COUNT(*) FROM dbo.BorrowRecords WHERE ReturnDate IS NULL");
        int sqlOverdue = queryOverdueCount(LocalDate.now());
        BigDecimal sqlFine = queryFineSum(from, to);
        boolean tc5 = s.totalTitles == sqlTitles
                && s.borrowing == sqlBorrowing
                && s.overdue == sqlOverdue
                && s.collectedFine.compareTo(sqlFine) == 0;
        check("TC5 - ReportDAO.getSummary khớp SQL trực tiếp LibraryDB", tc5,
                "titles=" + s.totalTitles + "/" + sqlTitles
                        + ", borrowing=" + s.borrowing + "/" + sqlBorrowing
                        + ", books=" + s.borrowingBooks
                        + ", overdue=" + s.overdue + "/" + sqlOverdue
                        + ", fine=" + s.collectedFine + "/" + sqlFine);

        // TC6: TopBooks & OverdueList hợp lệ (và overload 0 tham số hoạt động)
        List<Object[]> topBooks = reportDAO.getTopBooks(from, to);
        List<Object[]> overdueRows = reportDAO.getOverdueList(from, to);
        ReportDAO.Summary sDefault = reportDAO.getSummary();
        List<Object[]> overdueDefault = reportDAO.getOverdueList();
        boolean topValid = !topBooks.isEmpty() && topBooks.stream().allMatch(r -> ((Integer) r[3]) > 0);
        boolean overdueValid = overdueRows.stream().allMatch(r -> ((Long) r[5]) > 0);
        check("TC6 - TopBooks & OverdueList hợp lệ + overload 0 tham số",
                topValid && overdueValid && sDefault != null && overdueDefault.size() == sqlOverdue,
                "top=" + topBooks.size() + ", overdue=" + overdueRows.size() + ", defaultOverdue=" + overdueDefault.size());

        // TC7: Khởi tạo LoginFrame & ReportPanel.reload() trên Swing EDT không lỗi
        final boolean[] uiOk = new boolean[]{false};
        final String[] uiErr = new String[]{""};
        SwingUtilities.invokeAndWait(() -> {
            try {
                LoginFrame lf = new LoginFrame();
                lf.dispose();
                ReportPanel rp = new ReportPanel();
                rp.reload();
                uiOk[0] = true;
            } catch (Throwable t) {
                uiErr[0] = t.toString();
            }
        });
        check("TC7 - Khởi tạo LoginFrame & ReportPanel.reload() không lỗi", uiOk[0], uiOk[0] ? "OK" : uiErr[0]);

        System.out.println("=== KẾT QUẢ J12-15: PASS=" + passed + ", FAIL=" + failed + " ===");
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

    private static String[] findCredentialByRole(String role) throws Exception {
        String sql = "SELECT TOP 1 Username, Password FROM dbo.Users WHERE Role = ? ORDER BY UserID";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setNString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new String[]{rs.getString(1), rs.getString(2)} : null;
            }
        }
    }

    private static String toggleCase(String s) {
        if (s == null || s.isEmpty()) return s;
        char[] arr = s.toCharArray();
        for (int i = 0; i < arr.length; i++) {
            if (Character.isLetter(arr[i])) {
                arr[i] = Character.isUpperCase(arr[i])
                        ? Character.toLowerCase(arr[i])
                        : Character.toUpperCase(arr[i]);
                break;
            }
        }
        return new String(arr);
    }

    private static int queryInt(String sql) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static int queryOverdueCount(LocalDate today) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM dbo.BorrowRecords WHERE ReturnDate IS NULL AND DueDate < ?")) {
            ps.setDate(1, Date.valueOf(today));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static BigDecimal queryFineSum(LocalDate from, LocalDate to) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT ISNULL(SUM(FineAmount), 0) FROM dbo.Fines WHERE PaidStatus = N'Đã đóng' AND PaidAt >= ? AND PaidAt < ?")) {
            ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }
}
