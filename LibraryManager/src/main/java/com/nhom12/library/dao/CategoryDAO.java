package com.nhom12.library.dao;

import com.nhom12.library.model.Category;
import com.nhom12.library.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    public List<Category> getAll() throws Exception {
        List<Category> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT CategoryID, CategoryName FROM dbo.Categories ORDER BY CategoryName");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new Category(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }

    public void insert(String name) throws Exception {
        execute("INSERT INTO dbo.Categories (CategoryName) VALUES (?)", name);
    }

    public void update(int id, String name) throws Exception {
        execute("UPDATE dbo.Categories SET CategoryName = ? WHERE CategoryID = ?", name, id);
    }

    public void delete(int id) throws Exception {
        execute("DELETE FROM dbo.Categories WHERE CategoryID = ?", id);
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
