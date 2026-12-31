package com.nhom12.library.ui;

import com.nhom12.library.dao.ReportDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

/** Màn hình Thống kê & Báo cáo (Quest J12-06). */
public class ReportPanel extends JPanel {

    private final ReportDAO reportDAO = new ReportDAO();

    private final JLabel lblTotal = new JLabel("0");
    private final JLabel lblBorrowing = new JLabel("0");
    private final JLabel lblOverdue = new JLabel("0");
    private final JLabel lblFine = new JLabel("0đ");

    private final JTextField txtFrom = new JTextField(10);
    private final JTextField txtTo = new JTextField(10);

    private final DefaultTableModel topModel = readOnlyModel("Hạng", "Mã sách", "Tên sách", "Số lượt mượn");
    private final DefaultTableModel overdueModel =
            readOnlyModel("Mã phiếu", "Mã thẻ", "Độc giả", "SĐT", "Hạn trả", "Số ngày trễ");

    public ReportPanel() {
        setLayout(new BorderLayout(0, 12));

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.add(card("Tổng đầu sách", lblTotal, new Color(0x25, 0x63, 0xEB)));
        cards.add(card("Phiếu đang mượn", lblBorrowing, new Color(0x0F, 0x80, 0x76)));
        cards.add(card("Phiếu quá hạn", lblOverdue, new Color(0xDC, 0x26, 0x26)));
        cards.add(card("Tổng phạt đã thu", lblFine, new Color(0xB4, 0x53, 0x09)));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filter.add(new JLabel("Từ ngày:"));
        filter.add(txtFrom);
        filter.add(new JLabel("→ Đến ngày:"));
        filter.add(txtTo);
        JButton btnFilter = new JButton("Lọc");
        filter.add(btnFilter);
        filter.add(new JLabel("(yyyy-MM-dd, lọc Phạt đã thu, Top sách & Quá hạn)"));
        btnFilter.addActionListener(e -> reload());
        txtFrom.addActionListener(e -> reload());
        txtTo.addActionListener(e -> reload());

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.add(cards, BorderLayout.NORTH);
        top.add(filter, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 10));
        tables.add(table(topModel, "Top sách được mượn nhiều nhất"));
        tables.add(table(overdueModel, "Danh sách độc giả đang quá hạn trả sách"));
        add(tables, BorderLayout.CENTER);

        txtFrom.setText(LocalDate.now().withDayOfYear(1).toString());
        txtTo.setText(LocalDate.now().toString());
        // Không truy vấn ở đây: MainFrame gọi reload() khi mở thẻ Thống kê
    }

    public void reload() {
        LocalDate from;
        LocalDate to;
        try {
            from = LocalDate.parse(txtFrom.getText().trim());
            to = LocalDate.parse(txtTo.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Ngày phải có dạng yyyy-MM-dd (VD: 2026-12-31).");
            return;
        }
        if (from.isAfter(to)) {
            JOptionPane.showMessageDialog(this, "\"Từ ngày\" không được sau \"Đến ngày\".");
            return;
        }
        try {
            ReportDAO.Summary s = reportDAO.getSummary(from, to);
            lblTotal.setText(String.valueOf(s.totalTitles));
            lblBorrowing.setText(s.borrowing + " (" + s.borrowingBooks + " cuốn)");
            lblOverdue.setText(String.valueOf(s.overdue));
            lblFine.setText(NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"))
                    .format(s.collectedFine) + "đ");
            fill(topModel, reportDAO.getTopBooks(from, to));
            fill(overdueModel, reportDAO.getOverdueList(from, to));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể tải báo cáo:\n" + ex.getMessage(),
                    "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JPanel card(String title, JLabel value, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, color),
                new EmptyBorder(12, 16, 12, 16)));
        JLabel lbl = new JLabel(title);
        lbl.setForeground(new Color(0x64, 0x74, 0x8B));
        value.setFont(new Font("Segoe UI", Font.BOLD, 26));
        value.setForeground(color);
        card.add(lbl);
        card.add(value);
        return card;
    }

    private static JScrollPane table(DefaultTableModel model, String title) {
        JTable table = new JTable(model);
        table.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(title));
        return scroll;
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static void fill(DefaultTableModel model, List<Object[]> rows) {
        model.setRowCount(0);
        rows.forEach(model::addRow);
    }
}
