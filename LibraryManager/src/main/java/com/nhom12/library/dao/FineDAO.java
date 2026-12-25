package com.nhom12.library.dao;

import com.nhom12.library.model.Fine;
import com.nhom12.library.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO quản lý bảng dbo.Fines trong LibraryDB (Quest J12-09).
 */
public class FineDAO {

    public List<Fine> getFines(String paidFilter, String keyword) throws Exception {
        List<Fine> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT f.FineID, f.BorrowID, f.ReaderID, f.OverdueDays, f.FineAmount, "
              + "f.Reason, f.PaidStatus, f.PaidAt, r.CardCode, r.FullName AS ReaderName "
              + "FROM dbo.Fines f "
              + "INNER JOIN dbo.Readers r ON f.ReaderID = r.ReaderID "
              + "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (paidFilter != null && !paidFilter.trim().isEmpty() && !"Tất cả".equalsIgnoreCase(paidFilter.trim())) {
            sql.append("AND f.PaidStatus = ? ");
            params.add(paidFilter.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = "%" + keyword.trim() + "%";
            sql.append("AND (CAST(f.FineID AS NVARCHAR(20)) LIKE ? OR CAST(f.BorrowID AS NVARCHAR(20)) LIKE ? "
                     + "OR r.CardCode LIKE ? OR r.FullName LIKE ?) ");
            params.add(kw);
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        sql.append("ORDER BY f.FineID DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Fine f = new Fine();
                    f.setFineId(rs.getInt("FineID"));
                    f.setBorrowId(rs.getInt("BorrowID"));
                    f.setReaderId(rs.getInt("ReaderID"));
                    f.setOverdueDays(rs.getInt("OverdueDays"));
                    f.setFineAmount(rs.getBigDecimal("FineAmount"));
                    f.setReason(rs.getString("Reason"));
                    f.setPaidStatus(rs.getString("PaidStatus"));
                    Timestamp ts = rs.getTimestamp("PaidAt");
                    f.setPaidAt(ts == null ? null : ts.toLocalDateTime());
                    f.setReaderCode(rs.getString("CardCode"));
                    f.setReaderName(rs.getString("ReaderName"));
                    list.add(f);
                }
            }
        }
        return list;
    }

    public BigDecimal getTotalUnpaidFine() throws Exception {
        String sql = "SELECT ISNULL(SUM(FineAmount), 0) AS TotalUnpaid "
                   + "FROM dbo.Fines WHERE PaidStatus = N'Chưa đóng'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                BigDecimal val = rs.getBigDecimal("TotalUnpaid");
                return val == null ? BigDecimal.ZERO : val;
            }
        }
        return BigDecimal.ZERO;
    }

    public boolean markFinePaid(int fineId) throws Exception {
        String sql = "UPDATE dbo.Fines SET PaidStatus = N'Đã đóng', PaidAt = GETDATE() "
                   + "WHERE FineID = ? AND PaidStatus <> N'Đã đóng'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fineId);
            return ps.executeUpdate() > 0;
        }
    }
}
