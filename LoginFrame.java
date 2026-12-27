package com.nhom12.library.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.nhom12.library.dao.UserDAO;
import com.nhom12.library.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Cửa sổ đăng nhập (Quest J12-06). */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JCheckBox chkShow = new JCheckBox("Hiện mật khẩu");
    private final JButton btnLogin = new JButton("Đăng nhập");
    private final JButton btnExit = new JButton("Thoát");

    public LoginFrame() {
        super("Đăng nhập - LibraryManager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBorder(new EmptyBorder(28, 36, 28, 36));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        JLabel title = new JLabel("HỆ THỐNG QUẢN LÝ THƯ VIỆN", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(0x1E, 0x29, 0x3B));
        c.insets = new Insets(0, 0, 20, 0);
        root.add(title, c);

        c.insets = new Insets(4, 0, 4, 0);
        root.add(new JLabel("Tên đăng nhập (Username):"), c);
        root.add(txtUsername, c);
        root.add(new JLabel("Mật khẩu:"), c);
        root.add(txtPassword, c);
        root.add(chkShow, c);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        btnLogin.setBackground(new Color(0x25, 0x63, 0xEB));
        btnLogin.setForeground(Color.WHITE);
        buttons.add(btnLogin);
        buttons.add(btnExit);
        c.insets = new Insets(16, 0, 0, 0);
        root.add(buttons, c);

        char echo = txtPassword.getEchoChar();
        chkShow.addActionListener(e -> txtPassword.setEchoChar(chkShow.isSelected() ? (char) 0 : echo));
        btnLogin.addActionListener(e -> login());
        btnExit.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnLogin); // bấm Enter = Đăng nhập

        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên đăng nhập và mật khẩu.",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            User user = new UserDAO().login(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Sai tên đăng nhập hoặc mật khẩu.",
                        "Đăng nhập thất bại", JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
                return;
            }
            MainFrame main = new MainFrame();
            main.applySession(user);
            main.setVisible(true);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể đăng nhập:\n" + ex.getMessage(),
                    "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 8);
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
