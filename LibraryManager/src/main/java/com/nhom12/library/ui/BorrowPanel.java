package com.nhom12.library.ui;

import com.nhom12.library.dao.BorrowDAO;
import com.nhom12.library.dao.FineDAO;
import com.nhom12.library.model.Book;
import com.nhom12.library.model.BorrowDetail;
import com.nhom12.library.model.BorrowRecord;
import com.nhom12.library.model.Fine;
import com.nhom12.library.model.Reader;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Màn hình Lập Phiếu Mượn/Trả sách & Quản lý Phí phạt quá hạn (Quest J12-05 & J12-09).
 * Được thiết kế dạng NetBeans JPanelForm (.form) hỗ trợ kéo thả trong tab Design.
 */
public class BorrowPanel extends javax.swing.JPanel {

    private static final NumberFormat CURRENCY_FMT = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final BorrowDAO borrowDAO = new BorrowDAO();
    private final FineDAO fineDAO = new FineDAO();

    private final List<Reader> readerList = new ArrayList<>();
    private final List<Book> availableBooks = new ArrayList<>();
    private final Map<Integer, Integer> cartQuantities = new LinkedHashMap<>();
    private final Map<Integer, Book> cartBooks = new LinkedHashMap<>();

    private int currentUserId = 2; // Mặc định thủ thư (UserID = 2) khi chạy chưa qua LoginFrame

    public BorrowPanel() {
        initComponents();
        txtHanTra.setText(LocalDate.now().plusDays(14).toString());
        reloadAllData();
    }

    public void setCurrentUserId(int userId) {
        this.currentUserId = userId;
    }

    public void reloadAllData() {
        loadCombos();
        loadBorrowRecords();
        loadFines();
    }

    private void loadCombos() {
        try {
            readerList.clear();
            cboDocGia.removeAllItems();
            readerList.addAll(borrowDAO.getAllReaders());
            for (Reader r : readerList) {
                cboDocGia.addItem(r.toString());
            }

            availableBooks.clear();
            cboSach.removeAllItems();
            availableBooks.addAll(borrowDAO.getAvailableBooks());
            for (Book b : availableBooks) {
                cboSach.addItem(b.toString());
            }
        } catch (Exception ex) {
            showDbError("Không thể tải danh sách độc giả/sách từ LibraryDB:\n" + ex.getMessage());
        }
    }

    private void loadBorrowRecords() {
        try {
            String status = cboLocTrangThai.getSelectedItem() == null ? "Tất cả" : cboLocTrangThai.getSelectedItem().toString();
            String keyword = txtTimPhieu.getText().trim();
            List<BorrowRecord> rows = borrowDAO.getBorrowRecords(status, keyword);

            DefaultTableModel model = (DefaultTableModel) tblPhieuMuon.getModel();
            model.setRowCount(0);
            for (BorrowRecord br : rows) {
                model.addRow(new Object[]{
                    br.getBorrowId(),
                    br.getReaderCode(),
                    br.getReaderName(),
                    br.getBorrowDate() == null ? "" : br.getBorrowDate().toString(),
                    br.getDueDate() == null ? "" : br.getDueDate().toString(),
                    br.getReturnDate() == null ? "" : br.getReturnDate().toString(),
                    br.getStatus(),
                    br.getNote() == null ? "" : br.getNote()
                });
            }
            ((DefaultTableModel) tblChiTietPhieu.getModel()).setRowCount(0);
        } catch (Exception ex) {
            showDbError("Không thể tải danh sách phiếu mượn:\n" + ex.getMessage());
        }
    }

    private void loadBorrowDetails(int borrowId) {
        try {
            List<BorrowDetail> details = borrowDAO.getBorrowDetails(borrowId);
            DefaultTableModel model = (DefaultTableModel) tblChiTietPhieu.getModel();
            model.setRowCount(0);
            for (BorrowDetail d : details) {
                model.addRow(new Object[]{
                    d.getDetailId(),
                    d.getBookCode(),
                    d.getBookTitle(),
                    d.getQuantity(),
                    d.getReturnStatus(),
                    d.getActualReturnDate() == null ? "" : d.getActualReturnDate().toString()
                });
            }
        } catch (Exception ex) {
            showDbError("Không thể tải chi tiết phiếu mượn:\n" + ex.getMessage());
        }
    }

    private void loadFines() {
        try {
            String filter = cboLocPhat.getSelectedItem() == null ? "Tất cả" : cboLocPhat.getSelectedItem().toString();
            String keyword = txtTimPhat.getText().trim();
            List<Fine> fines = fineDAO.getFines(filter, keyword);

            DefaultTableModel model = (DefaultTableModel) tblPhiPhat.getModel();
            model.setRowCount(0);
            for (Fine f : fines) {
                model.addRow(new Object[]{
                    f.getFineId(),
                    f.getBorrowId(),
                    f.getReaderCode(),
                    f.getReaderName(),
                    f.getOverdueDays(),
                    formatMoney(f.getFineAmount()),
                    f.getReason(),
                    f.getPaidStatus(),
                    f.getPaidAt() == null ? "" : f.getPaidAt().format(DT_FMT)
                });
            }

            BigDecimal totalUnpaid = fineDAO.getTotalUnpaidFine();
            lblTongPhatChuaDong.setText("Tổng phí phạt chưa đóng: " + formatMoney(totalUnpaid));
        } catch (Exception ex) {
            showDbError("Không thể tải danh sách phí phạt:\n" + ex.getMessage());
        }
    }

    private void refreshCartTable() {
        DefaultTableModel model = (DefaultTableModel) tblGioSach.getModel();
        model.setRowCount(0);
        for (Map.Entry<Integer, Integer> entry : cartQuantities.entrySet()) {
            Book b = cartBooks.get(entry.getKey());
            if (b != null) {
                model.addRow(new Object[]{b.getBookCode(), b.getTitle(), entry.getValue()});
            }
        }
    }

    private void clearBorrowForm() {
        cartQuantities.clear();
        cartBooks.clear();
        refreshCartTable();
        spnSoLuong.setValue(1);
        txtHanTra.setText(LocalDate.now().plusDays(14).toString());
        txtGhiChu.setText("");
    }

    private String formatMoney(BigDecimal val) {
        if (val == null) {
            return "0đ";
        }
        return CURRENCY_FMT.format(val.longValue()) + "đ";
    }

    private void showDbError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lỗi cơ sở dữ liệu", JOptionPane.ERROR_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabMain = new javax.swing.JTabbedPane();
        pnlMuonTra = new javax.swing.JPanel();
        pnlLapPhieu = new javax.swing.JPanel();
        pnlFormFields = new javax.swing.JPanel();
        lblDocGia = new javax.swing.JLabel();
        cboDocGia = new javax.swing.JComboBox<>();
        lblSach = new javax.swing.JLabel();
        cboSach = new javax.swing.JComboBox<>();
        lblSoLuong = new javax.swing.JLabel();
        spnSoLuong = new javax.swing.JSpinner();
        lblHanTra = new javax.swing.JLabel();
        txtHanTra = new javax.swing.JTextField();
        lblGhiChu = new javax.swing.JLabel();
        txtGhiChu = new javax.swing.JTextField();
        pnlGioActions = new javax.swing.JPanel();
        btnThemSach = new javax.swing.JButton();
        btnXoaKhoiGio = new javax.swing.JButton();
        scrGioSach = new javax.swing.JScrollPane();
        tblGioSach = new javax.swing.JTable();
        pnlSubmitPhieu = new javax.swing.JPanel();
        btnLapPhieu = new javax.swing.JButton();
        btnLamMoiForm = new javax.swing.JButton();
        pnlDanhSachPhieu = new javax.swing.JPanel();
        pnlFilterPhieu = new javax.swing.JPanel();
        lblLocTrangThai = new javax.swing.JLabel();
        cboLocTrangThai = new javax.swing.JComboBox<>();
        txtTimPhieu = new javax.swing.JTextField();
        btnTimPhieu = new javax.swing.JButton();
        btnTraSach = new javax.swing.JButton();
        btnTaiLaiPhieu = new javax.swing.JButton();
        pnlTablesPhieu = new javax.swing.JPanel();
        scrPhieuMuon = new javax.swing.JScrollPane();
        tblPhieuMuon = new javax.swing.JTable();
        scrChiTietPhieu = new javax.swing.JScrollPane();
        tblChiTietPhieu = new javax.swing.JTable();
        pnlPhiPhat = new javax.swing.JPanel();
        pnlFilterPhat = new javax.swing.JPanel();
        lblLocPhat = new javax.swing.JLabel();
        cboLocPhat = new javax.swing.JComboBox<>();
        txtTimPhat = new javax.swing.JTextField();
        btnTimPhat = new javax.swing.JButton();
        btnDongPhat = new javax.swing.JButton();
        btnTaiLaiPhat = new javax.swing.JButton();
        scrPhiPhat = new javax.swing.JScrollPane();
        tblPhiPhat = new javax.swing.JTable();
        pnlPhatSummary = new javax.swing.JPanel();
        lblTongPhatChuaDong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 6, 6, 6));
        setLayout(new java.awt.BorderLayout());

        tabMain.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N

        pnlMuonTra.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pnlMuonTra.setLayout(new java.awt.BorderLayout(12, 10));

        pnlLapPhieu.setBorder(javax.swing.BorderFactory.createTitledBorder("Lập phiếu mượn mới"));
        pnlLapPhieu.setPreferredSize(new java.awt.Dimension(380, 0));
        pnlLapPhieu.setLayout(new java.awt.BorderLayout(0, 8));

        pnlFormFields.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8));
        pnlFormFields.setLayout(new java.awt.GridLayout(11, 1, 0, 4));

        lblDocGia.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblDocGia.setText("Độc giả:");
        pnlFormFields.add(lblDocGia);
        pnlFormFields.add(cboDocGia);

        lblSach.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSach.setText("Chọn sách mượn:");
        pnlFormFields.add(lblSach);
        pnlFormFields.add(cboSach);

        lblSoLuong.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSoLuong.setText("Số lượng:");
        pnlFormFields.add(lblSoLuong);

        spnSoLuong.setModel(new javax.swing.SpinnerNumberModel(1, 1, 10, 1));
        pnlFormFields.add(spnSoLuong);

        lblHanTra.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblHanTra.setText("Hạn trả (yyyy-MM-dd):");
        pnlFormFields.add(lblHanTra);
        pnlFormFields.add(txtHanTra);

        lblGhiChu.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblGhiChu.setText("Ghi chú:");
        pnlFormFields.add(lblGhiChu);
        pnlFormFields.add(txtGhiChu);

        pnlGioActions.setLayout(new java.awt.GridLayout(1, 2, 6, 0));

        btnThemSach.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnThemSach.setText("+ Thêm vào phiếu");
        btnThemSach.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThemSachActionPerformed(evt);
            }
        });
        pnlGioActions.add(btnThemSach);

        btnXoaKhoiGio.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnXoaKhoiGio.setText("Xóa dòng chọn");
        btnXoaKhoiGio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXoaKhoiGioActionPerformed(evt);
            }
        });
        pnlGioActions.add(btnXoaKhoiGio);

        pnlFormFields.add(pnlGioActions);

        pnlLapPhieu.add(pnlFormFields, java.awt.BorderLayout.PAGE_START);

        tblGioSach.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã sách", "Tên sách", "SL"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.Integer.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblGioSach.setRowHeight(24);
        scrGioSach.setViewportView(tblGioSach);

        pnlLapPhieu.add(scrGioSach, java.awt.BorderLayout.CENTER);

        pnlSubmitPhieu.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 8, 6, 8));
        pnlSubmitPhieu.setLayout(new java.awt.GridLayout(1, 2, 8, 0));

        btnLapPhieu.setBackground(new java.awt.Color(37, 99, 235));
        btnLapPhieu.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLapPhieu.setForeground(new java.awt.Color(255, 255, 255));
        btnLapPhieu.setText("Lập phiếu mượn");
        btnLapPhieu.setPreferredSize(new java.awt.Dimension(140, 36));
        btnLapPhieu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLapPhieuActionPerformed(evt);
            }
        });
        pnlSubmitPhieu.add(btnLapPhieu);

        btnLamMoiForm.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLamMoiForm.setText("Làm mới");
        btnLamMoiForm.setPreferredSize(new java.awt.Dimension(100, 36));
        btnLamMoiForm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLamMoiFormActionPerformed(evt);
            }
        });
        pnlSubmitPhieu.add(btnLamMoiForm);

        pnlLapPhieu.add(pnlSubmitPhieu, java.awt.BorderLayout.PAGE_END);

        pnlMuonTra.add(pnlLapPhieu, java.awt.BorderLayout.LINE_START);

        pnlDanhSachPhieu.setLayout(new java.awt.BorderLayout(0, 8));

        pnlFilterPhieu.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        pnlFilterPhieu.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 6));

        lblLocTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblLocTrangThai.setText("Trạng thái:");
        pnlFilterPhieu.add(lblLocTrangThai);

        cboLocTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Đang mượn", "Quá hạn", "Đã trả" }));
        cboLocTrangThai.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimPhieuActionPerformed(evt);
            }
        });
        pnlFilterPhieu.add(cboLocTrangThai);

        txtTimPhieu.setColumns(16);
        txtTimPhieu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimPhieuActionPerformed(evt);
            }
        });
        pnlFilterPhieu.add(txtTimPhieu);

        btnTimPhieu.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnTimPhieu.setText("Lọc / Tìm");
        btnTimPhieu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimPhieuActionPerformed(evt);
            }
        });
        pnlFilterPhieu.add(btnTimPhieu);

        btnTraSach.setBackground(new java.awt.Color(15, 128, 118));
        btnTraSach.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnTraSach.setForeground(new java.awt.Color(255, 255, 255));
        btnTraSach.setText("Xác nhận trả sách");
        btnTraSach.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTraSachActionPerformed(evt);
            }
        });
        pnlFilterPhieu.add(btnTraSach);

        btnTaiLaiPhieu.setText("Tải lại");
        btnTaiLaiPhieu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaiLaiPhieuActionPerformed(evt);
            }
        });
        pnlFilterPhieu.add(btnTaiLaiPhieu);

        pnlDanhSachPhieu.add(pnlFilterPhieu, java.awt.BorderLayout.PAGE_START);

        pnlTablesPhieu.setLayout(new java.awt.GridLayout(2, 1, 0, 10));

        scrPhieuMuon.setBorder(javax.swing.BorderFactory.createTitledBorder("Danh sách phiếu mượn (chọn dòng để xem chi tiết sách)"));

        tblPhieuMuon.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã phiếu", "Mã thẻ", "Độc giả", "Ngày mượn", "Hạn trả", "Ngày trả", "Trạng thái", "Ghi chú"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPhieuMuon.setRowHeight(25);
        tblPhieuMuon.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblPhieuMuon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPhieuMuonMouseClicked(evt);
            }
        });
        scrPhieuMuon.setViewportView(tblPhieuMuon);

        pnlTablesPhieu.add(scrPhieuMuon);

        scrChiTietPhieu.setBorder(javax.swing.BorderFactory.createTitledBorder("Chi tiết sách trong phiếu đang chọn"));

        tblChiTietPhieu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã CT", "Mã sách", "Tên sách", "Số lượng", "Tình trạng", "Ngày trả TT"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblChiTietPhieu.setRowHeight(25);
        scrChiTietPhieu.setViewportView(tblChiTietPhieu);

        pnlTablesPhieu.add(scrChiTietPhieu);

        pnlDanhSachPhieu.add(pnlTablesPhieu, java.awt.BorderLayout.CENTER);

        pnlMuonTra.add(pnlDanhSachPhieu, java.awt.BorderLayout.CENTER);

        tabMain.addTab("Lập phiếu & Mượn/Trả sách", pnlMuonTra);

        pnlPhiPhat.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pnlPhiPhat.setLayout(new java.awt.BorderLayout(0, 10));

        pnlFilterPhat.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        pnlFilterPhat.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 6));

        lblLocPhat.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblLocPhat.setText("Trạng thái đóng:");
        pnlFilterPhat.add(lblLocPhat);

        cboLocPhat.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Chưa đóng", "Đã đóng" }));
        cboLocPhat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimPhatActionPerformed(evt);
            }
        });
        pnlFilterPhat.add(cboLocPhat);

        txtTimPhat.setColumns(20);
        txtTimPhat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimPhatActionPerformed(evt);
            }
        });
        pnlFilterPhat.add(txtTimPhat);

        btnTimPhat.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnTimPhat.setText("Lọc / Tìm");
        btnTimPhat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTimPhatActionPerformed(evt);
            }
        });
        pnlFilterPhat.add(btnTimPhat);

        btnDongPhat.setBackground(new java.awt.Color(37, 99, 235));
        btnDongPhat.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnDongPhat.setForeground(new java.awt.Color(255, 255, 255));
        btnDongPhat.setText("Xác nhận đóng phạt");
        btnDongPhat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDongPhatActionPerformed(evt);
            }
        });
        pnlFilterPhat.add(btnDongPhat);

        btnTaiLaiPhat.setText("Tải lại");
        btnTaiLaiPhat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTaiLaiPhatActionPerformed(evt);
            }
        });
        pnlFilterPhat.add(btnTaiLaiPhat);

        pnlPhiPhat.add(pnlFilterPhat, java.awt.BorderLayout.PAGE_START);

        tblPhiPhat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã phạt", "Mã phiếu", "Mã thẻ", "Độc giả", "Ngày trễ", "Tiền phạt (VNĐ)", "Lý do", "Trạng thái", "Ngày đóng"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPhiPhat.setRowHeight(25);
        tblPhiPhat.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrPhiPhat.setViewportView(tblPhiPhat);

        pnlPhiPhat.add(scrPhiPhat, java.awt.BorderLayout.CENTER);

        pnlPhatSummary.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 12, 4));

        lblTongPhatChuaDong.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTongPhatChuaDong.setForeground(new java.awt.Color(220, 38, 38));
        lblTongPhatChuaDong.setText("Tổng phí phạt chưa đóng: 0đ");
        pnlPhatSummary.add(lblTongPhatChuaDong);

        pnlPhiPhat.add(pnlPhatSummary, java.awt.BorderLayout.PAGE_END);

        tabMain.addTab("Quản lý Phí phạt quá hạn", pnlPhiPhat);

        add(tabMain, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemSachActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemSachActionPerformed
        int idx = cboSach.getSelectedIndex();
        if (idx < 0 || idx >= availableBooks.size()) {
            JOptionPane.showMessageDialog(this, "Không có sách khả dụng để thêm.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Book book = availableBooks.get(idx);
        int qty = (Integer) spnSoLuong.getValue();
        int currentInCart = cartQuantities.getOrDefault(book.getBookId(), 0);
        if (currentInCart + qty > book.getAvailableQty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Số lượng vượt tồn kho! Sách \"" + book.getTitle() + "\" chỉ còn " + book.getAvailableQty() + " cuốn.",
                    "Cảnh báo tồn kho",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        cartBooks.put(book.getBookId(), book);
        cartQuantities.put(book.getBookId(), currentInCart + qty);
        refreshCartTable();
    }//GEN-LAST:event_btnThemSachActionPerformed

    private void btnXoaKhoiGioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaKhoiGioActionPerformed
        int row = tblGioSach.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một dòng sách trong phiếu để xóa.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String code = String.valueOf(tblGioSach.getValueAt(row, 0));
        Integer targetId = null;
        for (Map.Entry<Integer, Book> entry : cartBooks.entrySet()) {
            if (code.equals(entry.getValue().getBookCode())) {
                targetId = entry.getKey();
                break;
            }
        }
        if (targetId != null) {
            cartBooks.remove(targetId);
            cartQuantities.remove(targetId);
            refreshCartTable();
        }
    }//GEN-LAST:event_btnXoaKhoiGioActionPerformed

    private void btnLapPhieuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLapPhieuActionPerformed
        int readerIdx = cboDocGia.getSelectedIndex();
        if (readerIdx < 0 || readerIdx >= readerList.size()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn độc giả.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cartQuantities.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng thêm ít nhất 1 cuốn sách vào phiếu mượn.", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate dueDate;
        try {
            dueDate = LocalDate.parse(txtHanTra.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Hạn trả không đúng định dạng yyyy-MM-dd (VD: 2027-01-10).", "Sai định dạng ngày", JOptionPane.WARNING_MESSAGE);
            txtHanTra.requestFocusInWindow();
            return;
        }

        Reader reader = readerList.get(readerIdx);
        try {
            int borrowId = borrowDAO.createBorrow(reader.getReaderId(), currentUserId, dueDate, txtGhiChu.getText(), cartQuantities);
            JOptionPane.showMessageDialog(
                    this,
                    "Lập phiếu mượn #" + borrowId + " thành công!\nSố lượng tồn kho sách đã được tự động trừ.",
                    "Thành công",
                    JOptionPane.INFORMATION_MESSAGE
            );
            clearBorrowForm();
            reloadAllData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể lập phiếu mượn", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_btnLapPhieuActionPerformed

    private void btnLamMoiFormActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiFormActionPerformed
        clearBorrowForm();
    }//GEN-LAST:event_btnLamMoiFormActionPerformed

    private void btnTimPhieuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimPhieuActionPerformed
        loadBorrowRecords();
    }//GEN-LAST:event_btnTimPhieuActionPerformed

    private void btnTaiLaiPhieuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiLaiPhieuActionPerformed
        cboLocTrangThai.setSelectedIndex(0);
        txtTimPhieu.setText("");
        reloadAllData();
    }//GEN-LAST:event_btnTaiLaiPhieuActionPerformed

    private void tblPhieuMuonMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPhieuMuonMouseClicked
        int row = tblPhieuMuon.getSelectedRow();
        if (row >= 0) {
            int borrowId = (Integer) tblPhieuMuon.getValueAt(row, 0);
            loadBorrowDetails(borrowId);
        }
    }//GEN-LAST:event_tblPhieuMuonMouseClicked

    private void btnTraSachActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTraSachActionPerformed
        int row = tblPhieuMuon.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một phiếu mượn cần trả.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int borrowId = (Integer) tblPhieuMuon.getValueAt(row, 0);
        String status = String.valueOf(tblPhieuMuon.getValueAt(row, 6));
        if ("Đã trả".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "Phiếu mượn #" + borrowId + " đã trả trước đó.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Xác nhận trả toàn bộ sách của phiếu mượn #" + borrowId + "?",
                "Xác nhận trả sách",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            BorrowDAO.ReturnResult res = borrowDAO.returnBorrow(borrowId);
            String msg = "Đã trả sách cho phiếu #" + borrowId + " và cộng lại tồn kho.";
            if (res.overdueDays > 0) {
                msg += "\nQuá hạn " + res.overdueDays + " ngày — tự động tạo phí phạt: " + formatMoney(res.fineAmount);
            }
            JOptionPane.showMessageDialog(this, msg, "Hoàn tất trả sách", JOptionPane.INFORMATION_MESSAGE);
            reloadAllData();
        } catch (Exception ex) {
            showDbError("Không thể xử lý trả sách:\n" + ex.getMessage());
        }
    }//GEN-LAST:event_btnTraSachActionPerformed

    private void btnTimPhatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimPhatActionPerformed
        loadFines();
    }//GEN-LAST:event_btnTimPhatActionPerformed

    private void btnTaiLaiPhatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaiLaiPhatActionPerformed
        cboLocPhat.setSelectedIndex(0);
        txtTimPhat.setText("");
        loadFines();
    }//GEN-LAST:event_btnTaiLaiPhatActionPerformed

    private void btnDongPhatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDongPhatActionPerformed
        int row = tblPhiPhat.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một khoản phí phạt cần xác nhận.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int fineId = (Integer) tblPhiPhat.getValueAt(row, 0);
        String paidStatus = String.valueOf(tblPhiPhat.getValueAt(row, 7));
        if ("Đã đóng".equalsIgnoreCase(paidStatus)) {
            JOptionPane.showMessageDialog(this, "Khoản phạt #" + fineId + " đã được đóng trước đó.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Xác nhận độc giả đã đóng khoản phí phạt #" + fineId + "?",
                "Xác nhận đóng phạt",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (fineDAO.markFinePaid(fineId)) {
                JOptionPane.showMessageDialog(this, "Đã cập nhật trạng thái: Đã đóng.", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                loadFines();
            }
        } catch (Exception ex) {
            showDbError("Không thể cập nhật phí phạt:\n" + ex.getMessage());
        }
    }//GEN-LAST:event_btnDongPhatActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDongPhat;
    private javax.swing.JButton btnLamMoiForm;
    private javax.swing.JButton btnLapPhieu;
    private javax.swing.JButton btnTaiLaiPhat;
    private javax.swing.JButton btnTaiLaiPhieu;
    private javax.swing.JButton btnThemSach;
    private javax.swing.JButton btnTimPhat;
    private javax.swing.JButton btnTimPhieu;
    private javax.swing.JButton btnTraSach;
    private javax.swing.JButton btnXoaKhoiGio;
    private javax.swing.JComboBox<String> cboDocGia;
    private javax.swing.JComboBox<String> cboLocPhat;
    private javax.swing.JComboBox<String> cboLocTrangThai;
    private javax.swing.JComboBox<String> cboSach;
    private javax.swing.JLabel lblDocGia;
    private javax.swing.JLabel lblGhiChu;
    private javax.swing.JLabel lblHanTra;
    private javax.swing.JLabel lblLocPhat;
    private javax.swing.JLabel lblLocTrangThai;
    private javax.swing.JLabel lblSach;
    private javax.swing.JLabel lblSoLuong;
    private javax.swing.JLabel lblTongPhatChuaDong;
    private javax.swing.JPanel pnlDanhSachPhieu;
    private javax.swing.JPanel pnlFilterPhat;
    private javax.swing.JPanel pnlFilterPhieu;
    private javax.swing.JPanel pnlFormFields;
    private javax.swing.JPanel pnlGioActions;
    private javax.swing.JPanel pnlLapPhieu;
    private javax.swing.JPanel pnlMuonTra;
    private javax.swing.JPanel pnlPhatSummary;
    private javax.swing.JPanel pnlPhiPhat;
    private javax.swing.JPanel pnlSubmitPhieu;
    private javax.swing.JPanel pnlTablesPhieu;
    private javax.swing.JScrollPane scrChiTietPhieu;
    private javax.swing.JScrollPane scrGioSach;
    private javax.swing.JScrollPane scrPhiPhat;
    private javax.swing.JScrollPane scrPhieuMuon;
    private javax.swing.JSpinner spnSoLuong;
    private javax.swing.JTabbedPane tabMain;
    private javax.swing.JTable tblChiTietPhieu;
    private javax.swing.JTable tblGioSach;
    private javax.swing.JTable tblPhiPhat;
    private javax.swing.JTable tblPhieuMuon;
    private javax.swing.JTextField txtGhiChu;
    private javax.swing.JTextField txtHanTra;
    private javax.swing.JTextField txtTimPhat;
    private javax.swing.JTextField txtTimPhieu;
    // End of variables declaration//GEN-END:variables
}
