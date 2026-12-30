package com.nhom12.library;

import com.nhom12.library.dao.ReaderDAO;
import com.nhom12.library.model.Reader;
import com.nhom12.library.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

/**
 * Bộ kiểm thử thực tế J12-13 (đã sửa lại từ bản lỗi của Duy) cho luồng Độc giả & Thẻ thư viện trên LibraryDB.
 * Tự động dọn dữ liệu test tạm sau khi chạy.
 */
public class J12_13_ReaderTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== BẮT ĐẦU KIỂM THỬ J12-13 TRÊN LIBRARYDB ===");
        ReaderDAO dao = new ReaderDAO();

        // TC1: getAll & search
        List<Reader> all = dao.getAll();
        List<Reader> found = dao.search("DG-001");
        check("TC1 - Tải danh sách & tìm DG-001", !all.isEmpty() && !found.isEmpty(),
                "all=" + all.size() + ", found=" + found.size());

        // TC2: insert + chặn trùng CardCode
        String tmpCard = "DG-T999";
        Integer tmpId = null;
        try {
            Reader r = new Reader(0, tmpCard, "Nguyễn Test J12-13", "Nam", "0912345678",
                    "test1213@utt.edu.vn", "Hà Nội", "Hoạt động", null);
            boolean okIns = dao.insert(r);
            tmpId = r.getReaderId();
            check("TC2a - Thêm độc giả tạm thành công", okIns && tmpId > 0, "ReaderID=" + tmpId);
            check("TC2b - existsCardCode phát hiện mã thẻ trùng", dao.existsCardCode(tmpCard), "cardCode=" + tmpCard);

            try {
                Reader dup = new Reader(0, tmpCard, "Trùng mã", "Nữ", "0987654321",
                        "dup@utt.edu.vn", "Hà Nội", "Hoạt động", null);
                dao.insert(dup);
                check("TC2c - Chặn thêm trùng mã thẻ", false, "Không ném ngoại lệ!");
            } catch (IllegalArgumentException ex) {
                check("TC2c - Chặn thêm trùng mã thẻ", ex.getMessage().contains("đã tồn tại"), ex.getMessage());
            }

            // TC3: update
            r.setFullName("Nguyễn Test J12-13 (đã sửa)");
            r.setPhone("0999888777");
            boolean okUpd = dao.update(r);
            List<Reader> updatedList = dao.search(tmpCard);
            boolean persisted = !updatedList.isEmpty() && "0999888777".equals(updatedList.get(0).getPhone());
            check("TC3 - Cập nhật thông tin độc giả lưu SQL", okUpd && persisted,
                    persisted ? updatedList.get(0).getFullName() : "Không thấy phone mới");

            // TC4: updateCardStatus
            boolean locked = dao.updateCardStatus(tmpId, "Đã khóa");
            String statusNow = dao.search(tmpCard).get(0).getCardStatus();
            check("TC4a - Khóa thẻ độc giả", locked && "Đã khóa".equals(statusNow), "status=" + statusNow);
            boolean unlocked = dao.updateCardStatus(tmpId, "Hoạt động");
            statusNow = dao.search(tmpCard).get(0).getCardStatus();
            check("TC4b - Mở lại thẻ độc giả", unlocked && "Hoạt động".equals(statusNow), "status=" + statusNow);

            // TC5: getBorrowHistoryByReaderId (test JOIN BorrowRecords + BorrowDetails + Books)
            int borrowedReaderId = findInt("SELECT TOP 1 ReaderID FROM dbo.BorrowRecords ORDER BY BorrowID");
            List<Object[]> history = dao.getBorrowHistoryByReaderId(borrowedReaderId);
            check("TC5 - Truy vấn lịch sử mượn (JOIN 3 bảng, fix lỗi br.BookID)", !history.isEmpty(),
                    "readerId=" + borrowedReaderId + ", rows=" + history.size());

            // TC6: delete FK guard + delete tạm
            try {
                dao.delete(borrowedReaderId);
                check("TC6a - Chặn xóa cứng độc giả đã có phiếu mượn (FK)", false, "Không ném ForeignKeyException!");
            } catch (ReaderDAO.ForeignKeyException ex) {
                check("TC6a - Chặn xóa cứng độc giả đã có phiếu mượn (FK)", ex.getMessage().contains("BorrowRecords"), ex.getMessage());
            }

            boolean deleted = dao.delete(tmpId);
            check("TC6b - Xóa độc giả tạm thành công", deleted && !dao.existsCardCode(tmpCard), "ReaderID=" + tmpId);
            tmpId = null;
        } finally {
            if (tmpId != null) {
                try (Connection c = DBConnection.getConnection();
                     PreparedStatement ps = c.prepareStatement("DELETE FROM dbo.Readers WHERE ReaderID = ?")) {
                    ps.setInt(1, tmpId);
                    ps.executeUpdate();
                }
            }
        }

        System.out.println("=== KẾT QUẢ J12-13: PASS=" + passed + ", FAIL=" + failed + " ===");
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

    private static int findInt(String sql) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
