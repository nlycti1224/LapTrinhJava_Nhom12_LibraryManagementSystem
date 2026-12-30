package com.nhom12.library.dao;

import com.nhom12.library.model.Book;
import com.nhom12.library.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác bảng dbo.Books (J12-07 / J12-12).
 * Đã bổ sung kiểm tra hợp lệ nghiệp vụ (trùng mã sách, số lượng âm, AvailableQty > TotalQty) ngay ở tầng DAO.
 */
public class BookDAO {

    /** keyword rỗng = mọi sách; status "Tất cả" = mọi trạng thái. */
    public List<Book> search(String keyword, String status) throws Exception {
        String kw = keyword == null ? "" : keyword.trim();
        String st = status == null || status.isBlank() ? "Tất cả" : status;
        String sql = "SELECT b.BookID, b.BookCode, b.Title, b.CategoryID, b.AuthorID, b.Publisher, b.PublishYear, "
                + "b.TotalQty, b.AvailableQty, b.Location, b.Status, c.CategoryName, a.AuthorName "
                + "FROM dbo.Books b JOIN dbo.Categories c ON b.CategoryID = c.CategoryID "
                + "JOIN dbo.Authors a ON b.AuthorID = a.AuthorID "
                + "WHERE (b.BookCode LIKE ? ESCAPE '!' OR b.Title LIKE ? ESCAPE '!') AND (? = N'Tất cả' OR b.Status = ?) "
                + "ORDER BY b.BookCode";
        List<Book> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String like = "%" + kw.replace("!", "!!").replace("%", "!%").replace("_", "!_").replace("[", "![") + "%";
            ps.setNString(1, like);
            ps.setNString(2, like);
            ps.setNString(3, st);
            ps.setNString(4, st);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Book b = new Book(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getInt(5),
                            rs.getString(6), rs.getInt(7), rs.getInt(8), rs.getInt(9), rs.getString(10), rs.getString(11));
                    b.setCategoryName(rs.getString(12));
                    b.setAuthorName(rs.getString(13));
                    list.add(b);
                }
            }
        }
        return list;
    }

    public boolean existsBookCode(String bookCode, int excludeBookId) throws Exception {
        String code = bookCode == null ? "" : bookCode.trim();
        if (code.isEmpty()) {
            return false;
        }
        String sql = excludeBookId > 0
                ? "SELECT 1 FROM dbo.Books WHERE BookCode = ? AND BookID <> ?"
                : "SELECT 1 FROM dbo.Books WHERE BookCode = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setNString(1, code);
            if (excludeBookId > 0) {
                ps.setInt(2, excludeBookId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insert(Book b) throws Exception {
        validate(b, false);
        save("INSERT INTO dbo.Books (BookCode, Title, CategoryID, AuthorID, Publisher, PublishYear, "
                + "TotalQty, AvailableQty, Location, Status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", b, false);
    }

    public void update(Book b) throws Exception {
        validate(b, true);
        save("UPDATE dbo.Books SET BookCode = ?, Title = ?, CategoryID = ?, AuthorID = ?, Publisher = ?, "
                + "PublishYear = ?, TotalQty = ?, AvailableQty = ?, Location = ?, Status = ? WHERE BookID = ?", b, true);
    }

    public void delete(int bookId) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM dbo.Books WHERE BookID = ?")) {
            ps.setInt(1, bookId);
            ps.executeUpdate();
        }
    }

    private void validate(Book b, boolean isUpdate) throws Exception {
        if (b == null) {
            throw new IllegalArgumentException("Thông tin sách không hợp lệ.");
        }
        String code = b.getBookCode() == null ? "" : b.getBookCode().trim();
        String title = b.getTitle() == null ? "" : b.getTitle().trim();
        if (code.isEmpty() || title.isEmpty()) {
            throw new IllegalArgumentException("Mã sách và tên sách không được để trống.");
        }
        if (code.length() > 20 || title.length() > 200) {
            throw new IllegalArgumentException("Mã sách tối đa 20 ký tự, tên sách tối đa 200 ký tự.");
        }
        if (b.getPublishYear() < 1900 || b.getPublishYear() > 2100) {
            throw new IllegalArgumentException("Năm xuất bản phải từ 1900 đến 2100.");
        }
        if (b.getTotalQty() < 0 || b.getAvailableQty() < 0) {
            throw new IllegalArgumentException("Số lượng sách không được âm (TotalQty ≥ 0, AvailableQty ≥ 0).");
        }
        if (b.getAvailableQty() > b.getTotalQty()) {
            throw new IllegalArgumentException("Số lượng còn lại (AvailableQty) không được lớn hơn tổng số (TotalQty).");
        }
        if (existsBookCode(code, isUpdate ? b.getBookId() : -1)) {
            throw new IllegalArgumentException("Mã sách " + code + " đã tồn tại.");
        }
    }

    private void save(String sql, Book b, boolean hasId) throws Exception {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setNString(1, b.getBookCode().trim());
            ps.setNString(2, b.getTitle().trim());
            ps.setInt(3, b.getCategoryId());
            ps.setInt(4, b.getAuthorId());
            ps.setNString(5, b.getPublisher() == null ? "" : b.getPublisher().trim());
            ps.setInt(6, b.getPublishYear());
            ps.setInt(7, b.getTotalQty());
            ps.setInt(8, b.getAvailableQty());
            ps.setNString(9, b.getLocation() == null ? "" : b.getLocation().trim());
            ps.setNString(10, b.getStatus());
            if (hasId) ps.setInt(11, b.getBookId());
            ps.executeUpdate();
        }
    }
}
