package com.nhom12.library.dao;

import com.nhom12.library.model.Book;
import com.nhom12.library.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    /** keyword rỗng = mọi sách; status "Tất cả" = mọi trạng thái. */
    public List<Book> search(String keyword, String status) throws Exception {
        String sql = "SELECT b.BookID, b.BookCode, b.Title, b.CategoryID, b.AuthorID, b.Publisher, b.PublishYear, "
                + "b.TotalQty, b.AvailableQty, b.Location, b.Status, c.CategoryName, a.AuthorName "
                + "FROM dbo.Books b JOIN dbo.Categories c ON b.CategoryID = c.CategoryID "
                + "JOIN dbo.Authors a ON b.AuthorID = a.AuthorID "
                + "WHERE (b.BookCode LIKE ? ESCAPE '!' OR b.Title LIKE ? ESCAPE '!') AND (? = N'Tất cả' OR b.Status = ?) "
                + "ORDER BY b.BookCode";
        List<Book> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            String like = "%" + keyword.replace("!", "!!").replace("%", "!%").replace("_", "!_").replace("[", "![") + "%";
            ps.setNString(1, like);
            ps.setNString(2, like);
            ps.setNString(3, status);
            ps.setNString(4, status);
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

    public void insert(Book b) throws Exception {
        save("INSERT INTO dbo.Books (BookCode, Title, CategoryID, AuthorID, Publisher, PublishYear, "
                + "TotalQty, AvailableQty, Location, Status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", b, false);
    }

    public void update(Book b) throws Exception {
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

    private void save(String sql, Book b, boolean hasId) throws Exception {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setNString(1, b.getBookCode());
            ps.setNString(2, b.getTitle());
            ps.setInt(3, b.getCategoryId());
            ps.setInt(4, b.getAuthorId());
            ps.setNString(5, b.getPublisher());
            ps.setInt(6, b.getPublishYear());
            ps.setInt(7, b.getTotalQty());
            ps.setInt(8, b.getAvailableQty());
            ps.setNString(9, b.getLocation());
            ps.setNString(10, b.getStatus());
            if (hasId) ps.setInt(11, b.getBookId());
            ps.executeUpdate();
        }
    }
}
