package com.nhom12.library.ui;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;
import com.nhom12.library.dao.AuthDAO;
import com.nhom12.library.model.User;

/**
 * Cửa sổ chính (MainFrame) dạng NetBeans JFrameForm kéo thả (tab Design) — Quest J12-02.
 * Có sẵn khung CardLayout + Sidebar cho cả nhóm 12 lắp các phân hệ vào:
 * - CARD_BOOKS   (Khánh: J12-03/07)
 * - CARD_READERS (Duy: J12-04/08)
 * - CARD_BORROW  (Dương: J12-05/09 — đã nối sẵn BorrowPanel thật)
 * - CARD_REPORTS (Văn Anh: J12-06/10)
 */
public class MainFrame extends javax.swing.JFrame {

    public static final String CARD_BOOKS = "BOOKS";
    public static final String CARD_READERS = "READERS";
    public static final String CARD_BORROW = "BORROW";
    public static final String CARD_STAFF = "STAFF";
    public static final String CARD_REPORTS = "REPORTS";

    private static final Color SIDEBAR_BTN_BG = new Color(0x27, 0x34, 0x49);
    private static final Color SIDEBAR_BTN_ACTIVE = new Color(0x25, 0x63, 0xEB);
    private static final Color BORDER_COLOR = new Color(0xE2, 0xE8, 0xF0);

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, String> cardTitles = new LinkedHashMap<>();
    private final Map<String, JPanel> registeredPanels = new LinkedHashMap<>();

    private BorrowPanel borrowPanel;
    private BookPanel bookPanel;
    private ReaderPanel readerPanel;
    private StaffPanel staffPanel;
    private ReportPanel reportPanel;
    private User currentUser;
    private JButton btnStaff;
    private JButton btnChangePwd;

    public MainFrame() {
        initComponents();
        configureAppearance();
        initCardMetadata();
        initPanels();
        showCard(CARD_BORROW);
        setLocationRelativeTo(null);
    }

    private void configureAppearance() {
        pnlHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(0, 24, 0, 24)
        ));

        btnStaff = new JButton("Nhân viên & Tài khoản");
        btnStaff.setBackground(SIDEBAR_BTN_BG);
        btnStaff.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnStaff.setForeground(new Color(248, 250, 252));
        btnStaff.setBorderPainted(false);
        btnStaff.setFocusPainted(false);
        btnStaff.setHorizontalAlignment(SwingConstants.LEFT);
        btnStaff.setPreferredSize(new java.awt.Dimension(212, 44));
        btnStaff.addActionListener(e -> showCard(CARD_STAFF));
        pnlNavGrid.setLayout(new java.awt.GridLayout(5, 1, 0, 8));
        pnlNavGrid.add(btnStaff);

        Cursor hand = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
        JButton[] allBtns = {btnBooks, btnReaders, btnBorrow, btnStaff, btnReports, btnLogout};
        for (JButton b : allBtns) {
            b.setCursor(hand);
            b.setBorder(new EmptyBorder(10, 14, 10, 14));
        }

        navButtons.put(CARD_BOOKS, btnBooks);
        navButtons.put(CARD_READERS, btnReaders);
        navButtons.put(CARD_BORROW, btnBorrow);
        navButtons.put(CARD_STAFF, btnStaff);
        navButtons.put(CARD_REPORTS, btnReports);

        btnChangePwd = new JButton("Đổi mật khẩu");
        btnChangePwd.setCursor(hand);
        btnChangePwd.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnChangePwd.addActionListener(e -> showChangePasswordDialog());
        JPanel userBar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        userBar.setOpaque(false);
        userBar.add(lblUserInfo);
        userBar.add(btnChangePwd);
        pnlHeader.add(userBar, BorderLayout.LINE_END);
    }

    private void initCardMetadata() {
        cardTitles.put(CARD_BOOKS, "Quản lý Thể loại, Tác giả & Danh mục Sách");
        cardTitles.put(CARD_READERS, "Quản lý Độc giả & Thẻ thư viện");
        cardTitles.put(CARD_BORROW, "Lập Phiếu Mượn/Trả sách & Phí phạt quá hạn");
        cardTitles.put(CARD_STAFF, "Quản lý Nhân viên & Tài khoản hệ thống");
        cardTitles.put(CARD_REPORTS, "Thống kê & Báo cáo Thư viện");
    }

    private void initPanels() {
        bookPanel = new BookPanel();
        registerPanel(CARD_BOOKS, bookPanel);

        readerPanel = new ReaderPanel();
        registerPanel(CARD_READERS, readerPanel);

        borrowPanel = new BorrowPanel();
        registerPanel(CARD_BORROW, borrowPanel);

        staffPanel = new StaffPanel();
        registerPanel(CARD_STAFF, staffPanel);

        reportPanel = new ReportPanel();
        registerPanel(CARD_REPORTS, reportPanel);
    }

    private JPanel createPlaceholder(String message) {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        JLabel lbl = new JLabel(message, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lbl.setForeground(new Color(0x64, 0x74, 0x8B));
        pnl.add(lbl, BorderLayout.CENTER);
        return pnl;
    }

    public void registerPanel(String cardKey, JPanel panel) {
        JPanel previous = registeredPanels.put(cardKey, panel);
        if (previous != null) {
            contentPanel.remove(previous);
        }
        contentPanel.add(panel, cardKey);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void showCard(String cardKey) {
        CardLayout layout = (CardLayout) contentPanel.getLayout();
        layout.show(contentPanel, cardKey);
        lblHeaderTitle.setText(cardTitles.getOrDefault(cardKey, "LibraryManager"));

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(cardKey);
            entry.getValue().setBackground(active ? SIDEBAR_BTN_ACTIVE : SIDEBAR_BTN_BG);
        }

        if (CARD_BOOKS.equals(cardKey) && bookPanel != null) {
            bookPanel.reload();
        }
        if (CARD_READERS.equals(cardKey) && readerPanel != null) {
            readerPanel.reload();
        }
        if (CARD_BORROW.equals(cardKey) && borrowPanel != null) {
            borrowPanel.reloadAllData();
        }
        if (CARD_STAFF.equals(cardKey) && staffPanel != null) {
            staffPanel.reload();
        }
        if (CARD_REPORTS.equals(cardKey) && reportPanel != null) {
            reportPanel.reload();
        }
    }

    public void setCurrentUser(String fullName, String role) {
        lblUserInfo.setText("Xin chào: " + fullName + " (" + role + ")");
    }
    
    public void applySession(User user) {
        this.currentUser = user;
        if (user != null) {
            setCurrentUser(user.getFullName(), user.getRole());
            if (borrowPanel != null) {
                borrowPanel.setCurrentUserId(user.getUserId());
            }
            boolean isAdmin = "Admin".equalsIgnoreCase(user.getRole());
            if (btnStaff != null) {
                btnStaff.setVisible(isAdmin);
            }
            if (!isAdmin && staffPanel != null && staffPanel.isVisible()) {
                showCard(CARD_BORROW);
            }
        }
    }

    public boolean isStaffMenuVisible() {
        return btnStaff != null && btnStaff.isVisible();
    }

    private void showChangePasswordDialog() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng đăng nhập qua LoginFrame để đổi mật khẩu tài khoản hiện tại.",
                    "Chưa có phiên đăng nhập", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        javax.swing.JPasswordField txtNew = new javax.swing.JPasswordField(18);
        javax.swing.JPasswordField txtConfirm = new javax.swing.JPasswordField(18);
        JPanel form = new JPanel(new java.awt.GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Mật khẩu mới:"));
        form.add(txtNew);
        form.add(new JLabel("Xác nhận mật khẩu:"));
        form.add(txtConfirm);
        int res = JOptionPane.showConfirmDialog(this, form,
                "Đổi mật khẩu - " + currentUser.getUsername(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }
        String newPwd = new String(txtNew.getPassword()).trim();
        String confirmPwd = new String(txtConfirm.getPassword()).trim();
        if (newPwd.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mật khẩu mới không được để trống.",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newPwd.equals(confirmPwd)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp.",
                    "Không khớp", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            boolean ok = new AuthDAO().changePassword(currentUser.getUserId(), newPwd);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Đã đổi mật khẩu thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy tài khoản để cập nhật.",
                        "Thất bại", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi đổi mật khẩu:\n" + ex.getMessage(),
                    "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlSidebar = new javax.swing.JPanel();
        pnlBrand = new javax.swing.JPanel();
        lblBrand = new javax.swing.JLabel();
        lblSubBrand = new javax.swing.JLabel();
        pnlNavButtons = new javax.swing.JPanel();
        pnlNavGrid = new javax.swing.JPanel();
        btnBooks = new javax.swing.JButton();
        btnReaders = new javax.swing.JButton();
        btnBorrow = new javax.swing.JButton();
        btnReports = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        pnlRightWrapper = new javax.swing.JPanel();
        pnlHeader = new javax.swing.JPanel();
        lblHeaderTitle = new javax.swing.JLabel();
        lblUserInfo = new javax.swing.JLabel();
        contentPanel = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("LibraryManager - Hệ thống Quản lý Thư viện (Nhóm 12)");
        setMinimumSize(new java.awt.Dimension(1024, 680));
        setPreferredSize(new java.awt.Dimension(1220, 760));

        pnlSidebar.setBackground(new java.awt.Color(30, 41, 59));
        pnlSidebar.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 14, 20, 14));
        pnlSidebar.setPreferredSize(new java.awt.Dimension(240, 0));
        pnlSidebar.setLayout(new java.awt.BorderLayout(0, 20));

        pnlBrand.setOpaque(false);
        pnlBrand.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        lblBrand.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblBrand.setForeground(new java.awt.Color(248, 250, 252));
        lblBrand.setText("LIBRARY MANAGER");
        pnlBrand.add(lblBrand);

        lblSubBrand.setForeground(new java.awt.Color(148, 163, 184));
        lblSubBrand.setText("Nhóm 12 · Java Swing + SQL");
        pnlBrand.add(lblSubBrand);

        pnlSidebar.add(pnlBrand, java.awt.BorderLayout.PAGE_START);

        pnlNavButtons.setOpaque(false);
        pnlNavButtons.setLayout(new java.awt.BorderLayout());

        pnlNavGrid.setOpaque(false);
        pnlNavGrid.setLayout(new java.awt.GridLayout(4, 1, 0, 8));

        btnBooks.setBackground(new java.awt.Color(39, 52, 73));
        btnBooks.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnBooks.setForeground(new java.awt.Color(248, 250, 252));
        btnBooks.setText("Sách & Danh mục");
        btnBooks.setBorderPainted(false);
        btnBooks.setFocusPainted(false);
        btnBooks.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnBooks.setPreferredSize(new java.awt.Dimension(212, 44));
        btnBooks.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBooksActionPerformed(evt);
            }
        });
        pnlNavGrid.add(btnBooks);

        btnReaders.setBackground(new java.awt.Color(39, 52, 73));
        btnReaders.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnReaders.setForeground(new java.awt.Color(248, 250, 252));
        btnReaders.setText("Độc giả & Thẻ");
        btnReaders.setBorderPainted(false);
        btnReaders.setFocusPainted(false);
        btnReaders.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnReaders.setPreferredSize(new java.awt.Dimension(212, 44));
        btnReaders.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReadersActionPerformed(evt);
            }
        });
        pnlNavGrid.add(btnReaders);

        btnBorrow.setBackground(new java.awt.Color(39, 52, 73));
        btnBorrow.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnBorrow.setForeground(new java.awt.Color(248, 250, 252));
        btnBorrow.setText("Mượn/Trả & Phí phạt");
        btnBorrow.setBorderPainted(false);
        btnBorrow.setFocusPainted(false);
        btnBorrow.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnBorrow.setPreferredSize(new java.awt.Dimension(212, 44));
        btnBorrow.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBorrowActionPerformed(evt);
            }
        });
        pnlNavGrid.add(btnBorrow);

        btnReports.setBackground(new java.awt.Color(39, 52, 73));
        btnReports.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnReports.setForeground(new java.awt.Color(248, 250, 252));
        btnReports.setText("Thống kê báo cáo");
        btnReports.setBorderPainted(false);
        btnReports.setFocusPainted(false);
        btnReports.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnReports.setPreferredSize(new java.awt.Dimension(212, 44));
        btnReports.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportsActionPerformed(evt);
            }
        });
        pnlNavGrid.add(btnReports);

        pnlNavButtons.add(pnlNavGrid, java.awt.BorderLayout.PAGE_START);

        pnlSidebar.add(pnlNavButtons, java.awt.BorderLayout.CENTER);

        btnLogout.setBackground(new java.awt.Color(153, 27, 27));
        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLogout.setForeground(new java.awt.Color(248, 250, 252));
        btnLogout.setText("Đăng xuất");
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnLogout.setPreferredSize(new java.awt.Dimension(212, 44));
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        pnlSidebar.add(btnLogout, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(pnlSidebar, java.awt.BorderLayout.LINE_START);

        pnlRightWrapper.setBackground(new java.awt.Color(248, 250, 252));
        pnlRightWrapper.setLayout(new java.awt.BorderLayout());

        pnlHeader.setBackground(new java.awt.Color(255, 255, 255));
        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 24, 0, 24));
        pnlHeader.setPreferredSize(new java.awt.Dimension(0, 60));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblHeaderTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblHeaderTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblHeaderTitle.setText("Mượn/Trả & Phí phạt");
        pnlHeader.add(lblHeaderTitle, java.awt.BorderLayout.LINE_START);

        lblUserInfo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblUserInfo.setForeground(new java.awt.Color(71, 85, 105));
        lblUserInfo.setText("Người dùng: Thủ thư (LibraryDB)");
        pnlHeader.add(lblUserInfo, java.awt.BorderLayout.LINE_END);

        pnlRightWrapper.add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        contentPanel.setBackground(new java.awt.Color(248, 250, 252));
        contentPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        contentPanel.setLayout(new java.awt.CardLayout());
        pnlRightWrapper.add(contentPanel, java.awt.BorderLayout.CENTER);

        getContentPane().add(pnlRightWrapper, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnBooksActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBooksActionPerformed
        showCard(CARD_BOOKS);
    }//GEN-LAST:event_btnBooksActionPerformed

    private void btnReadersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReadersActionPerformed
        showCard(CARD_READERS);
    }//GEN-LAST:event_btnReadersActionPerformed

    private void btnBorrowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBorrowActionPerformed
        showCard(CARD_BORROW);
    }//GEN-LAST:event_btnBorrowActionPerformed

    private void btnReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportsActionPerformed
        showCard(CARD_REPORTS);
    }//GEN-LAST:event_btnReportsActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn thoát chương trình?",
                "Xác nhận đăng xuất",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }//GEN-LAST:event_btnLogoutActionPerformed

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 8);

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBooks;
    private javax.swing.JButton btnBorrow;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnReaders;
    private javax.swing.JButton btnReports;
    private javax.swing.JPanel contentPanel;
    private javax.swing.JLabel lblBrand;
    private javax.swing.JLabel lblHeaderTitle;
    private javax.swing.JLabel lblSubBrand;
    private javax.swing.JLabel lblUserInfo;
    private javax.swing.JPanel pnlBrand;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlNavButtons;
    private javax.swing.JPanel pnlNavGrid;
    private javax.swing.JPanel pnlRightWrapper;
    private javax.swing.JPanel pnlSidebar;
    // End of variables declaration//GEN-END:variables
}
