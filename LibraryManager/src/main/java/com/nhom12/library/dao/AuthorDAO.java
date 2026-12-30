package com.nhom12.library.dao;

import com.nhom12.library.model.Author;
import com.nhom12.library.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuthorDAO {

    public List<Author> getAll() throws Exception {
        List<Author> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT AuthorID, AuthorName FROM dbo.Authors ORDER BY AuthorName");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new Author(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }

    public void insert(String name) throws Exception {
        execute("INSERT INTO dbo.Authors (AuthorName) VALUES (?)", name);
    }

    public void update(int id, String name) throws Exception {
        execute("UPDATE dbo.Authors SET AuthorName = ? WHERE AuthorID = ?", name, id);
    }

    public void delete(int id) throws Exception {
        execute("DELETE FROM dbo.Authors WHERE AuthorID = ?", id);
    }

    private void execute(String sql, Object... params) throws Exception {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                if (params[i] instanceof String s) {
                    ps.setNString(i + 1, s);
                } else {
                    ps.setObject(i + 1, params[i]);
                }
            }
            ps.executeUpdate();
        }
    }
}
