package com.nhom12.library;

import com.nhom12.library.dao.AuthorDAO;
import com.nhom12.library.dao.BookDAO;
import com.nhom12.library.dao.CategoryDAO;
import com.nhom12.library.model.Author;
import com.nhom12.library.model.Book;
import com.nhom12.library.model.Category;
import com.nhom12.library.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Bộ kiểm thử thực tế J12-12 (Admin làm hộ) cho luồng Thể loại, Tác giả & Sách trên LibraryDB (SQL Server).
 * Tự động dọn dữ liệu test tạm sau khi chạy để giữ nguyên dữ liệu mẫu sạch sẽ.
 */
public class J12_12_BookCatalogTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== BẮT ĐẦU KIỂM THỬ J12-12 TRÊN LIBRARYDB ===");
        CategoryDAO categoryDAO = new CategoryDAO();
        AuthorDAO authorDAO = new AuthorDAO();
        BookDAO bookDAO = new BookDAO();

        String tmpCatName = "TEST_J12_12_Thể loại tạm";
        String tmpAuthorName = "TEST_J12_12_Tác giả tạm";
        String tmpBookCode = "TST-J1212";

        // TC1: CategoryDAO CRUD + chặn trùng tên + chặn xóa FK
        Integer tmpCatId = null;
        try {
            categoryDAO.insert(tmpCatName);
            tmpCatId = findOptionalId("SELECT CategoryID FROM dbo.Categories WHERE CategoryName = ?", tmpCatName);
            check("TC1a - Thêm thể loại tạm thành công", tmpCatId != null, "CategoryID=" + tmpCatId);

            try {
                categoryDAO.insert(tmpCatName);
                check("TC1b - Chặn thêm trùng tên thể loại", false, "Không ném SQLException!");
            } catch (SQLException ex) {
                check("TC1b - Chặn thêm trùng tên thể loại", ex.getErrorCode() == 2627 || ex.getErrorCode() == 2601,
                        "SQL errorCode=" + ex.getErrorCode());
            }

            categoryDAO.update(tmpCatId, tmpCatName + " (sửa)");
            Integer renamedId = findOptionalId("SELECT CategoryID FROM dbo.Categories WHERE CategoryName = ?", tmpCatName + " (sửa)");
            check("TC1c - Sửa tên thể loại thành công", renamedId != null && renamedId.equals(tmpCatId),
                    "CategoryID=" + renamedId);

            int activeCatId = findInt("SELECT TOP 1 CategoryID FROM dbo.Books ORDER BY BookID");
            try {
                categoryDAO.delete(activeCatId);
                check("TC1d - Chặn xóa thể loại đang có sách (FK)", false, "Không ném SQLException!");
            } catch (SQLException ex) {
                check("TC1d - Chặn xóa thể loại đang có sách (FK)", ex.getErrorCode() == 547,
                        "SQL errorCode=" + ex.getErrorCode());
            }
        } finally {
            if (tmpCatId != null) {
                execUpdate("DELETE FROM dbo.Categories WHERE CategoryID = ?", tmpCatId);
            }
        }

        // TC2: AuthorDAO CRUD + chặn xóa FK
        Integer tmpAuthorId = null;
        try {
            authorDAO.insert(tmpAuthorName);
            tmpAuthorId = findOptionalId("SELECT AuthorID FROM dbo.Authors WHERE AuthorName = ?", tmpAuthorName);
            check("TC2a - Thêm tác giả tạm thành công", tmpAuthorId != null, "AuthorID=" + tmpAuthorId);

            int activeAuthorId = findInt("SELECT TOP 1 AuthorID FROM dbo.Books ORDER BY BookID");
            try {
                authorDAO.delete(activeAuthorId);
                check("TC2b - Chặn xóa tác giả đang có sách (FK)", false, "Không ném SQLException!");
            } catch (SQLException ex) {
                check("TC2b - Chặn xóa tác giả đang có sách (FK)", ex.getErrorCode() == 547,
                        "SQL errorCode=" + ex.getErrorCode());
            }
        } finally {
            if (tmpAuthorId != null) {
                execUpdate("DELETE FROM dbo.Authors WHERE AuthorID = ?", tmpAuthorId);
            }
        }

        // TC3: BookDAO.search
        List<Book> allBooks = bookDAO.search("", "Tất cả");
        List<Book> outBooks = bookDAO.search("", "Hết sách");
        List<Book> javaBooks = bookDAO.search("Java", "Tất cả");
        check("TC3 - Search lấy đủ dữ liệu mẫu LibraryDB",
                allBooks.size() >= 10 && !outBooks.isEmpty() && !javaBooks.isEmpty(),
                "total=" + allBooks.size() + ", outOfStock=" + outBooks.size() + ", java=" + javaBooks.size());

        List<Category> cats = categoryDAO.getAll();
        List<Author> authors = authorDAO.getAll();
        int catId = cats.get(0).getCategoryId();
        int authorId = authors.get(0).getAuthorId();

        // TC4: Chặn trùng BookCode (BK-001)
        try {
            Book dup = new Book(0, "BK-001", "Sách trùng mã", catId, authorId, "NXB Test", 2025, 5, 5, "A1", "Còn sách");
            bookDAO.insert(dup);
            check("TC4 - Chặn thêm trùng mã sách BK-001", false, "Không ném ngoại lệ!");
        } catch (IllegalArgumentException ex) {
            check("TC4 - Chặn thêm trùng mã sách BK-001", ex.getMessage().contains("đã tồn tại"), ex.getMessage());
        }

        // TC5: Chặn số lượng âm
        try {
            Book neg = new Book(0, tmpBookCode, "Sách âm", catId, authorId, "NXB Test", 2025, -1, 0, "A1", "Hết sách");
            bookDAO.insert(neg);
            check("TC5 - Chặn TotalQty âm", false, "Không ném ngoại lệ!");
        } catch (IllegalArgumentException ex) {
            check("TC5 - Chặn TotalQty âm", ex.getMessage().contains("không được âm"), ex.getMessage());
        }

        // TC6: Chặn AvailableQty > TotalQty
        try {
            Book over = new Book(0, tmpBookCode, "Sách lệch số lượng", catId, authorId, "NXB Test", 2025, 3, 5, "A1", "Còn sách");
            bookDAO.insert(over);
            check("TC6 - Chặn AvailableQty > TotalQty", false, "Không ném ngoại lệ!");
        } catch (IllegalArgumentException ex) {
            check("TC6 - Chặn AvailableQty > TotalQty", ex.getMessage().contains("không được lớn hơn"), ex.getMessage());
        }

        // TC7: CRUD sách tạm hợp lệ + chặn xóa FK BK-001
        Integer tmpBookId = null;
        try {
            Book okBook = new Book(0, tmpBookCode, "Sách kiểm thử J12-12", catId, authorId, "NXB UTT", 2026, 4, 2, "Kệ Z1", "Còn sách");
            bookDAO.insert(okBook);
            tmpBookId = findOptionalId("SELECT BookID FROM dbo.Books WHERE BookCode = ?", tmpBookCode);
            check("TC7a - Thêm sách hợp lệ thành công", tmpBookId != null, "BookID=" + tmpBookId);

            Book edited = new Book(tmpBookId, tmpBookCode, "Sách kiểm thử J12-12 (đã sửa)", catId, authorId, "NXB UTT", 2026, 5, 5, "Kệ Z2", "Còn sách");
            bookDAO.update(edited);
            int updatedQty = findInt("SELECT AvailableQty FROM dbo.Books WHERE BookID = " + tmpBookId);
            check("TC7b - Cập nhật sách thành công", updatedQty == 5, "AvailableQty=" + updatedQty);

            int borrowedBookId = findInt("SELECT TOP 1 BookID FROM dbo.BorrowDetails ORDER BY DetailID");
            try {
                bookDAO.delete(borrowedBookId);
                check("TC7c - Chặn xóa sách đã có trong phiếu mượn (FK)", false, "Không ném SQLException!");
            } catch (SQLException ex) {
                check("TC7c - Chặn xóa sách đã có trong phiếu mượn (FK)", ex.getErrorCode() == 547,
                        "SQL errorCode=" + ex.getErrorCode());
            }

            bookDAO.delete(tmpBookId);
            Integer afterDel = findOptionalId("SELECT BookID FROM dbo.Books WHERE BookCode = ?", tmpBookCode);
            tmpBookId = null;
            check("TC7d - Xóa sách tạm thành công", afterDel == null, "afterDel=" + afterDel);
        } finally {
            if (tmpBookId != null) {
                execUpdate("DELETE FROM dbo.Books WHERE BookID = ?", tmpBookId);
            }
        }

        System.out.println("=== KẾT QUẢ J12-12: PASS=" + passed + ", FAIL=" + failed + " ===");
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

    private static Integer findOptionalId(String sql, String param) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setNString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    private static void execUpdate(String sql, int id) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
