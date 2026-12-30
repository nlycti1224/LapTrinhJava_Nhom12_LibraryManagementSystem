package com.nhom12.library.ui;

import com.nhom12.library.dao.ReaderDAO;
import com.nhom12.library.model.Reader;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * UI quản lý Độc giả & Thẻ thư viện (J12-04 / J12-08 — đã sửa package & nối JDBC SQL Server qua ReaderDAO).
 */
public class ReaderPanel extends JPanel {
    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Font UI_FONT_PLAIN = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font UI_FONT_BOLD = new Font("Segoe UI", Font.BOLD, 12);

    private final ReaderDAO readerDAO = new ReaderDAO();

    private final JTextField txtSearch = new JTextField(22);
    private final JTextField txtCardCode = new JTextField();
    private final JTextField txtFullName = new JTextField();
    private final JTextField txtPhone = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextArea txtAddress = new JTextArea(3, 20);
    private final JTextField txtCreatedAt = new JTextField();
    private final JRadioButton rbMale = new JRadioButton("Nam", true);
    private final JRadioButton rbFemale = new JRadioButton("Nữ");
    private final JRadioButton rbOther = new JRadioButton("Khác");
    private final JComboBox<String> cboStatus = new JComboBox<>(
            new String[]{"Hoạt động", "Đã khóa", "Hết hạn"});

    private final DefaultTableModel readerModel = new DefaultTableModel(
            new String[]{"ID", "Mã thẻ", "Họ và tên", "Giới tính", "Số điện thoại", "Email", "Trạng thái", "Ngày tạo"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel historyModel = new DefaultTableModel(
            new String[]{"Mã sách", "Tên sách", "Ngày mượn", "Hạn trả", "Ngày trả", "Trạng thái"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tblReaders = new JTable(readerModel);
    private final JTable tblHistory = new JTable(historyModel);
    private final List<Reader> currentReaders = new ArrayList<>();

    private int selectedReaderId = -1;
    private boolean creatingNew = false;
    private boolean updatingSelection = false;
    private boolean searchFailed = false;

    public ReaderPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        configureEvents();
        loadReadersFromDb(null);
    }

    /** Tải lại danh sách độc giả & lịch sử mượn từ LibraryDB. */
    public void reload() {
        loadReadersFromDb(txtSearch.getText().trim());
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("QUẢN LÝ ĐỘC GIẢ & THẺ THƯ VIỆN");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(31, 55, 86));
        JLabel subtitle = new JLabel("JDBC SQL Server • Cấp thẻ • Khóa/Mở thẻ • Lịch sử mượn");
        subtitle.setFont(UI_FONT_PLAIN);
        subtitle.setForeground(new Color(105, 117, 133));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(subtitle);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        searchPanel.setOpaque(false);
        txtSearch.setToolTipText("Nhập mã thẻ, họ tên hoặc số điện thoại");
        txtSearch.setPreferredSize(new Dimension(235, 32));
        JButton btnSearch = button("Tìm kiếm", new Color(33, 92, 165));
        btnSearch.addActionListener(e -> loadReadersFromDb(txtSearch.getText().trim()));
        JLabel lblSearch = new JLabel("Tìm độc giả:");
        lblSearch.setFont(UI_FONT_BOLD);
        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(searchPanel, BorderLayout.EAST);
        return header;
    }

    private JComponent createMainContent() {
        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setOpaque(false);
        content.add(createReaderForm(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout(10, 10));
        right.setOpaque(false);
        right.add(createReaderTable(), BorderLayout.CENTER);
        right.add(createHistoryTable(), BorderLayout.SOUTH);
        content.add(right, BorderLayout.CENTER);
        return content;
    }

    private JPanel createReaderForm() {
        JPanel panel = cardPanel();
        panel.setPreferredSize(new Dimension(310, 0));
        panel.setLayout(new BorderLayout(8, 10));
        panel.add(sectionTitle("THÔNG TIN ĐỘC GIẢ"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 0, 2, 0);

        txtCreatedAt.setEditable(false);

        addField(fields, c, "Mã thẻ (CardCode)", txtCardCode);
        addField(fields, c, "Họ và tên", txtFullName);

        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        genderPanel.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        group.add(rbMale); group.add(rbFemale); group.add(rbOther);
        rbMale.setOpaque(false); rbFemale.setOpaque(false); rbOther.setOpaque(false);
        genderPanel.add(rbMale); genderPanel.add(rbFemale); genderPanel.add(rbOther);
        addField(fields, c, "Giới tính", genderPanel);

        addField(fields, c, "Số điện thoại (10 số)", txtPhone);
        addField(fields, c, "Email", txtEmail);

        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        txtAddress.setFont(UI_FONT_PLAIN);
        addField(fields, c, "Địa chỉ", new JScrollPane(txtAddress));

        addField(fields, c, "Trạng thái thẻ", cboStatus);
        addField(fields, c, "Ngày tạo", txtCreatedAt);

        JPanel actions = new JPanel(new GridLayout(0, 2, 8, 8));
        actions.setOpaque(false);
        JButton btnNew = button("+ Cấp thẻ mới", new Color(25, 130, 92));
        JButton btnSave = button("Lưu / Sửa", new Color(33, 92, 165));
        JButton btnToggle = button("Khóa / Mở thẻ", new Color(186, 112, 24));
        JButton btnDelete = button("Xóa độc giả", new Color(176, 52, 52));
        JButton btnRefresh = button("Làm mới", new Color(75, 88, 104));

        actions.add(btnNew); actions.add(btnSave);
        actions.add(btnToggle); actions.add(btnDelete);
        actions.add(btnRefresh);

        btnNew.addActionListener(e -> prepareNewReader());
        btnSave.addActionListener(e -> saveReader());
        btnToggle.addActionListener(e -> toggleCardStatus());
        btnDelete.addActionListener(e -> deleteReader());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadReadersFromDb(null);
        });

        panel.add(fields, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createReaderTable() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(8, 8));
        panel.add(sectionTitle("DANH SÁCH ĐỘC GIẢ"), BorderLayout.NORTH);

        styleTable(tblReaders);
        tblReaders.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblReaders.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());
        panel.add(new JScrollPane(tblReaders), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createHistoryTable() {
        JPanel panel = cardPanel();
        panel.setPreferredSize(new Dimension(0, 195));
        panel.setLayout(new BorderLayout(8, 8));
        panel.add(sectionTitle("LỊCH SỬ / SÁCH ĐANG MƯỢN"), BorderLayout.NORTH);
        styleTable(tblHistory);
        panel.add(new JScrollPane(tblHistory), BorderLayout.CENTER);
        return panel;
    }

    private void configureEvents() {
        tblReaders.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updatingSelection) {
                fillFormFromSelectedRow();
            }
        });
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { loadReadersFromDb(txtSearch.getText().trim()); }
            public void removeUpdate(DocumentEvent e) { loadReadersFromDb(txtSearch.getText().trim()); }
            public void changedUpdate(DocumentEvent e) { loadReadersFromDb(txtSearch.getText().trim()); }
        });
    }

    private void loadReadersFromDb(String keyword) {
        try {
            currentReaders.clear();
            currentReaders.addAll(
                    (keyword == null || keyword.isEmpty()) ? readerDAO.getAll() : readerDAO.search(keyword)
            );
            searchFailed = false;
            readerModel.setRowCount(0);
            for (Reader r : currentReaders) {
                String created = r.getCreatedAt() == null ? "" : r.getCreatedAt().format(DATE_TIME_FMT);
                readerModel.addRow(new Object[]{
                        r.getReaderId(), r.getCardCode(), r.getFullName(), r.getGender(),
                        safeText(r.getPhone()), safeText(r.getEmail()), r.getCardStatus(), created
                });
            }
            if (readerModel.getRowCount() > 0) {
                tblReaders.setRowSelectionInterval(0, 0);
            } else {
                clearForm();
                historyModel.setRowCount(0);
            }
        } catch (Exception ex) {
            if (!searchFailed) {
                showMessage("Lỗi tải danh sách độc giả: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
            }
            searchFailed = true;
        }
    }

    private void fillFormFromSelectedRow() {
        int viewRow = tblReaders.getSelectedRow();
        if (viewRow < 0) return;
        int modelRow = tblReaders.convertRowIndexToModel(viewRow);
        int id = Integer.parseInt(String.valueOf(readerModel.getValueAt(modelRow, 0)));
        Reader r = findById(id);
        if (r == null) return;

        creatingNew = false;
        selectedReaderId = r.getReaderId();
        txtCardCode.setText(safeText(r.getCardCode()));
        txtCardCode.setEditable(false);
        txtFullName.setText(safeText(r.getFullName()));
        txtPhone.setText(safeText(r.getPhone()));
        txtEmail.setText(safeText(r.getEmail()));
        txtAddress.setText(safeText(r.getAddress()));
        cboStatus.setSelectedItem(r.getCardStatus());
        txtCreatedAt.setText(r.getCreatedAt() == null ? "" : r.getCreatedAt().format(DATE_TIME_FMT));
        rbMale.setSelected("Nam".equals(r.getGender()));
        rbFemale.setSelected("Nữ".equals(r.getGender()));
        rbOther.setSelected("Khác".equals(r.getGender()));
        loadHistoryFromDb(r.getReaderId());
    }

    private void loadHistoryFromDb(int readerId) {
        historyModel.setRowCount(0);
        try {
            for (Object[] row : readerDAO.getBorrowHistoryByReaderId(readerId)) {
                historyModel.addRow(row);
            }
        } catch (Exception ex) {
            showMessage("Lỗi tải lịch sử mượn: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prepareNewReader() {
        creatingNew = true;
        selectedReaderId = -1;
        updatingSelection = true;
        tblReaders.clearSelection();
        updatingSelection = false;
        clearForm();
        txtCardCode.setEditable(true);
        txtCardCode.requestFocusInWindow();
    }

    private String validateForm() {
        String code = txtCardCode.getText().trim();
        String name = txtFullName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();

        if (code.isEmpty() || name.isEmpty()) {
            return "Mã thẻ và Họ tên không được để trống.";
        }
        if (!phone.matches("\\d{10}")) {
            return "Số điện thoại phải gồm đúng 10 chữ số.";
        }
        if (!email.isEmpty() && !email.contains("@")) {
            return "Email không hợp lệ (cần có ký tự @).";
        }
        return null;
    }

    private void saveReader() {
        String err = validateForm();
        if (err != null) {
            showMessage(err, JOptionPane.WARNING_MESSAGE);
            return;
        }

        Reader r = new Reader();
        r.setReaderId(selectedReaderId);
        r.setCardCode(txtCardCode.getText().trim());
        r.setFullName(txtFullName.getText().trim());
        r.setGender(rbMale.isSelected() ? "Nam" : rbFemale.isSelected() ? "Nữ" : "Khác");
        r.setPhone(txtPhone.getText().trim());
        r.setEmail(txtEmail.getText().trim());
        r.setAddress(txtAddress.getText().trim());
        r.setCardStatus(String.valueOf(cboStatus.getSelectedItem()));

        try {
            if (creatingNew || selectedReaderId <= 0) {
                if (readerDAO.existsCardCode(r.getCardCode())) {
                    showMessage("Mã thẻ " + r.getCardCode() + " đã tồn tại.", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (readerDAO.insert(r)) {
                    creatingNew = false;
                    selectedReaderId = r.getReaderId();
                    loadReadersFromDb(txtSearch.getText().trim());
                    selectReaderById(r.getReaderId());
                    showMessage("Đã thêm độc giả " + r.getCardCode() + " vào SQL Server.", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                if (readerDAO.update(r)) {
                    loadReadersFromDb(txtSearch.getText().trim());
                    selectReaderById(r.getReaderId());
                    showMessage("Đã cập nhật độc giả " + r.getCardCode() + ".", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (IllegalArgumentException ex) {
            showMessage(ex.getMessage(), JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            showMessage("Lỗi lưu dữ liệu: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleCardStatus() {
        if (selectedReaderId <= 0) {
            showMessage("Vui lòng chọn một độc giả.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Reader r = findById(selectedReaderId);
        if (r == null) return;

        String nextStatus = "Đã khóa".equals(r.getCardStatus()) ? "Hoạt động" : "Đã khóa";
        try {
            if (readerDAO.updateCardStatus(r.getReaderId(), nextStatus)) {
                loadReadersFromDb(txtSearch.getText().trim());
                selectReaderById(r.getReaderId());
            }
        } catch (Exception ex) {
            showMessage("Lỗi cập nhật trạng thái thẻ: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteReader() {
        if (selectedReaderId <= 0) {
            showMessage("Vui lòng chọn một độc giả.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Reader r = findById(selectedReaderId);
        if (r == null) return;

        int ans = JOptionPane.showConfirmDialog(
                this, "Xóa độc giả " + r.getFullName() + " (" + r.getCardCode() + ")?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION
        );
        if (ans != JOptionPane.YES_OPTION) return;

        try {
            if (readerDAO.delete(r.getReaderId())) {
                loadReadersFromDb(txtSearch.getText().trim());
                showMessage("Đã xóa độc giả.", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (ReaderDAO.ForeignKeyException fkEx) {
            int lockOpt = JOptionPane.showConfirmDialog(
                    this, fkEx.getMessage(), "Ràng buộc khóa ngoại", JOptionPane.YES_NO_OPTION
            );
            if (lockOpt == JOptionPane.YES_OPTION) {
                try {
                    readerDAO.updateCardStatus(r.getReaderId(), "Đã khóa");
                    loadReadersFromDb(txtSearch.getText().trim());
                    selectReaderById(r.getReaderId());
                } catch (Exception ex) {
                    showMessage("Lỗi khóa thẻ: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception ex) {
            showMessage("Lỗi xóa độc giả: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtCardCode.setText("");
        txtFullName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        txtCreatedAt.setText("");
        rbMale.setSelected(true);
        cboStatus.setSelectedItem("Hoạt động");
    }

    private Reader findById(int id) {
        for (Reader r : currentReaders) {
            if (r.getReaderId() == id) return r;
        }
        return null;
    }

    private void selectReaderById(int id) {
        for (int i = 0; i < readerModel.getRowCount(); i++) {
            if (Integer.parseInt(String.valueOf(readerModel.getValueAt(i, 0))) == id) {
                int viewRow = tblReaders.convertRowIndexToView(i);
                if (viewRow >= 0) {
                    tblReaders.setRowSelectionInterval(viewRow, viewRow);
                    fillFormFromSelectedRow();
                }
                return;
            }
        }
    }

    private static String safeText(String s) {
        return s == null ? "" : s;
    }

    private void addField(JPanel panel, GridBagConstraints c, String label, JComponent comp) {
        c.gridx = 0; c.weightx = 1; c.gridy++;
        JLabel l = new JLabel(label);
        l.setFont(UI_FONT_BOLD);
        l.setForeground(new Color(65, 77, 93));
        panel.add(l, c);

        c.gridy++;
        if (comp instanceof JScrollPane) {
            Component view = ((JScrollPane) comp).getViewport().getView();
            if (view != null) view.setFont(UI_FONT_PLAIN);
        } else {
            comp.setFont(UI_FONT_PLAIN);
            comp.setPreferredSize(new Dimension(220, 29));
        }
        panel.add(comp, c);
    }

    private JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 237)), new EmptyBorder(12, 12, 12, 12)));
        return p;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(38, 65, 96));
        return label;
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.putClientProperty("JButton.background", color);
        b.putClientProperty("JButton.foreground", Color.WHITE);
        b.setBorder(new EmptyBorder(8, 10, 8, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void styleTable(JTable table) {
        table.setFont(UI_FONT_PLAIN);
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(232, 236, 241));
        table.setSelectionBackground(new Color(220, 235, 250));
        table.setSelectionForeground(new Color(30, 55, 80));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        table.getTableHeader().setBackground(new Color(239, 243, 248));
        table.getTableHeader().setForeground(new Color(55, 70, 88));
        table.setAutoCreateRowSorter(true);
    }

    private void showMessage(String message, int type) {
        JOptionPane.showMessageDialog(this, message, "Quản lý độc giả", type);
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = value == null ? "" : value.toString();
            setFont(UI_FONT_BOLD);
            if (!isSelected) {
                if ("Hoạt động".equals(status)) {
                    setBackground(new Color(225, 247, 235));
                    setForeground(new Color(20, 115, 68));
                } else if ("Đã khóa".equals(status)) {
                    setBackground(new Color(253, 232, 232));
                    setForeground(new Color(165, 38, 38));
                } else {
                    setBackground(new Color(254, 243, 199));
                    setForeground(new Color(146, 92, 14));
                }
            }
            return c;
        }
    }
}
