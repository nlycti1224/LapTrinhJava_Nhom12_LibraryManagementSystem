package com.nhom12.library.ui;

import com.nhom12.library.dao.UserDAO;
import com.nhom12.library.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UI Quản lý Nhân viên & Tài khoản hệ thống (CRUD dbo.Users trên SQL Server LibraryDB).
 */
public class StaffPanel extends JPanel {

    private static final Font UI_FONT_PLAIN = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font UI_FONT_BOLD = new Font("Segoe UI", Font.BOLD, 12);

    private final UserDAO userDAO = new UserDAO();

    private final JTextField txtSearch = new JTextField(22);
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JTextField txtFullName = new JTextField();
    private final JComboBox<String> cboRole = new JComboBox<>(new String[]{"Thủ thư", "Admin"});

    private final DefaultTableModel userModel = new DefaultTableModel(
            new String[]{"ID", "Tài khoản", "Họ và tên", "Vai trò"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tblUsers = new JTable(userModel);
    private final List<User> currentUsers = new ArrayList<>();

    private int selectedUserId = -1;
    private boolean creatingNew = false;
    private boolean updatingSelection = false;
    private boolean searchFailed = false;

    public StaffPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        configureEvents();
        loadUsers(null);
    }

    public void reload() {
        loadUsers(txtSearch.getText().trim());
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("QUẢN LÝ NHÂN VIÊN & TÀI KHOẢN");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(31, 55, 86));
        JLabel subtitle = new JLabel("JDBC SQL Server • CRUD dbo.Users • Phân quyền Admin / Thủ thư");
        subtitle.setFont(UI_FONT_PLAIN);
        subtitle.setForeground(new Color(105, 117, 133));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(subtitle);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        searchPanel.setOpaque(false);
        txtSearch.setPreferredSize(new Dimension(235, 32));
        txtSearch.setToolTipText("Tìm theo tài khoản, họ tên hoặc vai trò");
        JButton btnSearch = button("Tìm kiếm", new Color(33, 92, 165));
        btnSearch.addActionListener(e -> loadUsers(txtSearch.getText().trim()));
        JLabel lblSearch = new JLabel("Tìm nhân viên:");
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
        content.add(createFormCard(), BorderLayout.WEST);
        content.add(createTableCard(), BorderLayout.CENTER);
        return content;
    }

    private JPanel createFormCard() {
        JPanel panel = cardPanel();
        panel.setPreferredSize(new Dimension(320, 0));
        panel.setLayout(new BorderLayout(8, 12));
        panel.add(sectionTitle("THÔNG TIN NHÂN VIÊN"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 3, 0);

        addField(fields, c, "Tên đăng nhập (Username)", txtUsername);
        addField(fields, c, "Mật khẩu (để trống nếu giữ nguyên)", txtPassword);
        addField(fields, c, "Họ và tên", txtFullName);
        addField(fields, c, "Vai trò", cboRole);

        JLabel note = new JLabel("<html><i>Lưu ý: Không thể xóa tài khoản Admin cuối cùng hoặc nhân viên đã lập phiếu mượn.</i></html>");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setForeground(new Color(105, 117, 133));
        c.gridy++;
        c.insets = new Insets(10, 0, 0, 0);
        fields.add(note, c);

        JPanel actions = new JPanel(new GridLayout(2, 2, 8, 8));
        actions.setOpaque(false);
        JButton btnNew = button("+ Thêm mới", new Color(25, 130, 92));
        JButton btnSave = button("Lưu / Sửa", new Color(33, 92, 165));
        JButton btnDelete = button("Xóa nhân viên", new Color(176, 52, 52));
        JButton btnRefresh = button("Làm mới", new Color(75, 88, 104));

        actions.add(btnNew); actions.add(btnSave);
        actions.add(btnDelete); actions.add(btnRefresh);

        btnNew.addActionListener(e -> prepareNewUser());
        btnSave.addActionListener(e -> saveUser());
        btnDelete.addActionListener(e -> deleteUser());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadUsers(null);
        });

        panel.add(fields, BorderLayout.NORTH);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createTableCard() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(8, 8));
        panel.add(sectionTitle("DANH SÁCH NHÂN VIÊN & TÀI KHOẢN"), BorderLayout.NORTH);

        tblUsers.setFont(UI_FONT_PLAIN);
        tblUsers.setRowHeight(30);
        tblUsers.setShowVerticalLines(false);
        tblUsers.setGridColor(new Color(232, 236, 241));
        tblUsers.setSelectionBackground(new Color(220, 235, 250));
        tblUsers.setSelectionForeground(new Color(30, 55, 80));
        tblUsers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblUsers.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tblUsers.getTableHeader().setBackground(new Color(239, 243, 248));
        tblUsers.getTableHeader().setForeground(new Color(55, 70, 88));
        tblUsers.setAutoCreateRowSorter(true);
        tblUsers.getColumnModel().getColumn(3).setCellRenderer(new RoleCellRenderer());
        panel.add(new JScrollPane(tblUsers), BorderLayout.CENTER);
        return panel;
    }

    private void configureEvents() {
        tblUsers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updatingSelection) {
                fillFormFromSelectedRow();
            }
        });
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { loadUsers(txtSearch.getText().trim()); }
            public void removeUpdate(DocumentEvent e) { loadUsers(txtSearch.getText().trim()); }
            public void changedUpdate(DocumentEvent e) { loadUsers(txtSearch.getText().trim()); }
        });
    }

    private void loadUsers(String keyword) {
        try {
            currentUsers.clear();
            currentUsers.addAll((keyword == null || keyword.isEmpty()) ? userDAO.getAll() : userDAO.search(keyword));
            searchFailed = false;
            userModel.setRowCount(0);
            for (User u : currentUsers) {
                userModel.addRow(new Object[]{u.getUserId(), u.getUsername(), u.getFullName(), u.getRole()});
            }
            if (userModel.getRowCount() > 0) {
                tblUsers.setRowSelectionInterval(0, 0);
            } else {
                clearForm();
            }
        } catch (Exception ex) {
            if (!searchFailed) {
                showMessage("Lỗi tải danh sách nhân viên: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
            }
            searchFailed = true;
        }
    }

    private void fillFormFromSelectedRow() {
        int viewRow = tblUsers.getSelectedRow();
        if (viewRow < 0) return;
        int modelRow = tblUsers.convertRowIndexToModel(viewRow);
        int id = Integer.parseInt(String.valueOf(userModel.getValueAt(modelRow, 0)));
        User u = findById(id);
        if (u == null) return;

        creatingNew = false;
        selectedUserId = u.getUserId();
        txtUsername.setText(u.getUsername());
        txtPassword.setText("");
        txtFullName.setText(u.getFullName());
        cboRole.setSelectedItem(u.getRole());
    }

    private void prepareNewUser() {
        creatingNew = true;
        selectedUserId = -1;
        updatingSelection = true;
        tblUsers.clearSelection();
        updatingSelection = false;
        clearForm();
        txtUsername.requestFocusInWindow();
    }

    private void saveUser() {
        User u = new User();
        u.setUserId(selectedUserId);
        u.setUsername(txtUsername.getText().trim());
        u.setPassword(new String(txtPassword.getPassword()).trim());
        u.setFullName(txtFullName.getText().trim());
        u.setRole(String.valueOf(cboRole.getSelectedItem()));

        try {
            if (creatingNew || selectedUserId <= 0) {
                if (userDAO.insert(u)) {
                    creatingNew = false;
                    selectedUserId = u.getUserId();
                    loadUsers(txtSearch.getText().trim());
                    selectById(u.getUserId());
                    showMessage("Đã thêm nhân viên " + u.getUsername() + ".", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                if (userDAO.update(u)) {
                    loadUsers(txtSearch.getText().trim());
                    selectById(u.getUserId());
                    showMessage("Đã cập nhật nhân viên " + u.getUsername() + ".", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (IllegalArgumentException ex) {
            showMessage(ex.getMessage(), JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            showMessage("Lỗi lưu nhân viên: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteUser() {
        if (selectedUserId <= 0) {
            showMessage("Vui lòng chọn một nhân viên.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User u = findById(selectedUserId);
        if (u == null) return;

        int ans = JOptionPane.showConfirmDialog(
                this, "Xóa tài khoản " + u.getFullName() + " (" + u.getUsername() + ")?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION
        );
        if (ans != JOptionPane.YES_OPTION) return;

        try {
            if (userDAO.delete(u.getUserId())) {
                loadUsers(txtSearch.getText().trim());
                showMessage("Đã xóa nhân viên.", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalStateException | UserDAO.ForeignKeyException ex) {
            showMessage(ex.getMessage(), JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            showMessage("Lỗi xóa nhân viên: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtFullName.setText("");
        cboRole.setSelectedItem("Thủ thư");
    }

    private User findById(int id) {
        for (User u : currentUsers) {
            if (u.getUserId() == id) return u;
        }
        return null;
    }

    private void selectById(int id) {
        for (int i = 0; i < userModel.getRowCount(); i++) {
            if (Integer.parseInt(String.valueOf(userModel.getValueAt(i, 0))) == id) {
                int viewRow = tblUsers.convertRowIndexToView(i);
                if (viewRow >= 0) {
                    tblUsers.setRowSelectionInterval(viewRow, viewRow);
                    fillFormFromSelectedRow();
                }
                return;
            }
        }
    }

    private void addField(JPanel panel, GridBagConstraints c, String label, JComponent comp) {
        c.gridx = 0; c.weightx = 1; c.gridy++;
        JLabel l = new JLabel(label);
        l.setFont(UI_FONT_BOLD);
        l.setForeground(new Color(65, 77, 93));
        panel.add(l, c);
        c.gridy++;
        comp.setFont(UI_FONT_PLAIN);
        comp.setPreferredSize(new Dimension(240, 31));
        panel.add(comp, c);
    }

    private JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 237)), new EmptyBorder(13, 13, 13, 13)));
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
        b.setBorder(new EmptyBorder(9, 10, 9, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void showMessage(String message, int type) {
        JOptionPane.showMessageDialog(this, message, "Quản lý nhân viên", type);
    }

    private static class RoleCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String role = value == null ? "" : value.toString();
            setFont(UI_FONT_BOLD);
            if (!isSelected) {
                if ("Admin".equals(role)) {
                    setBackground(new Color(224, 231, 255));
                    setForeground(new Color(49, 46, 129));
                } else {
                    setBackground(new Color(225, 247, 235));
                    setForeground(new Color(20, 115, 68));
                }
            }
            return c;
        }
    }
}
