package com.nhom12.library.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Lớp mở kết nối JDBC tới SQL Server (LibraryDB) cho Nhóm 12 (Quest J12-02).
 */
public class DBConnection {

    // ====== SỬA 2 DÒNG NÀY CHO KHỚP SQL MÁY BẠN ======
    private static final String USER = "sa";
    private static final String PASS = "123456";
    // =================================================

    private static final String SERVER = "localhost";
    private static final String PORT = "1433";
    private static final String DB_NAME = "LibraryDB";

    private static final String URL =
            "jdbc:sqlserver://" + SERVER + ":" + PORT
            + ";databaseName=" + DB_NAME
            + ";encrypt=true;trustServerCertificate=true";

    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("Không tìm thấy driver SQL Server JDBC.");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {
            System.out.println("Kết nối LibraryDB thành công!");
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) AS Total FROM dbo.Books")) {
                if (rs.next()) {
                    System.out.println("Tổng số đầu sách: " + rs.getInt("Total"));
                }
            }
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) AS Total FROM dbo.Readers")) {
                if (rs.next()) {
                    System.out.println("Tổng số độc giả: " + rs.getInt("Total"));
                }
            }
        } catch (Exception e) {
            System.err.println("Kết nối LibraryDB thất bại: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
