package com.nhom12.library.ui;

import java.awt.*;
import java.util.Objects;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/** Phân hệ Sách & Danh mục (Quest J12-03). Dữ liệu giả lập, chưa nối DB (J12-07). */
public class BookPanel extends JPanel {

    private static final int CODE = 0, TITLE = 1, CATEGORY = 2, AUTHOR = 3, PUBLISHER = 4,
            YEAR = 5, TOTAL = 6, AVAILABLE = 7, LOCATION = 8, STATUS = 9;
    private static final String IN_STOCK = "Còn sách", OUT_OF_STOCK = "Hết sách";
    private static final Color PRIMARY = new Color(0x25, 0x63, 0xEB);

    private final DefaultTableModel model = new DefaultTableModel(new String[]{
        "Mã sách", "Tên sách", "Thể loại", "Tác giả", "Nhà xuất bản",
        "Năm XB", "Tổng số", "Còn lại", "Vị trí kệ", "Trạng thái"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
        @Override public Class<?> getColumnClass(int column) {
            return column == YEAR || column == TOTAL || column == AVAILABLE ? Integer.class : String.class;
        }
    };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    private final DefaultComboBoxModel<String> categories = new DefaultComboBoxModel<>(
            new String[]{"Văn học", "Khoa học", "Lịch sử", "Công nghệ", "Thiếu nhi"});
    private final DefaultComboBoxModel<String> authors = new DefaultComboBoxModel<>(
            new String[]{"Nguyễn Nhật Ánh", "Nam Cao", "Tô Hoài", "Nguyễn Du", "Đặng Thai Mai"});

    private final JTextField txtSearch = new JTextField(24);
    private final JComboBox<String> cboStatus = new JComboBox<>(new String[]{"Tất cả", IN_STOCK, OUT_OF_STOCK});
    private final JTextField txtCode = new JTextField(), txtTitle = new JTextField(),
            txtPublisher = new JTextField(), txtYear = new JTextField(), txtTotal = new JTextField(),
            txtAvailable = new JTextField(), txtLocation = new JTextField();
    // Mỗi combo có model riêng để chọn ở form không làm đổi danh sách quản lý
    private final JComboBox<String> cboCategory = new JComboBox<>();
    private final JComboBox<String> cboAuthor = new JComboBox<>();

    public BookPanel() {
        super(new BorderLayout());
        bind(cboCategory, categories);
        bind(cboAuthor, authors);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Danh sách sách", createBookTab());
        tabs.addTab("Thể loại & Tác giả", new CategoryAuthorPanel(categories, authors,
                v -> isUsed(CATEGORY, v), v -> isUsed(AUTHOR, v)));
        add(tabs);

        loadSampleData();
        clearForm();
    }

    private static void bind(JComboBox<String> combo, DefaultComboBoxModel<String> source) {
        Runnable sync = () -> {
            Object selected = combo.getSelectedItem();
            combo.removeAllItems();
            for (int i = 0; i < source.getSize(); i++) combo.addItem(source.getElementAt(i));
            combo.setSelectedItem(selected);
        };
        source.addListDataListener(new javax.swing.event.ListDataListener() {
            public void intervalAdded(javax.swing.event.ListDataEvent e) { sync.run(); }
            public void intervalRemoved(javax.swing.event.ListDataEvent e) { sync.run(); }
            public void contentsChanged(javax.swing.event.ListDataEvent e) { }
        });
        sync.run();
    }

    private JPanel createBookTab() {
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.add(new JLabel("Tìm mã/tên sách:"));
        filter.add(txtSearch);
        filter.add(new JLabel("Trạng thái:"));
        filter.add(cboStatus);
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        cboStatus.addActionListener(e -> applyFilter());

        table.setRowSorter(sorter);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {70, 220, 90, 130, 100, 65, 65, 65, 70, 85};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillForm();
        });

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(filter, BorderLayout.NORTH);
        panel.add(new JScrollPane(table));
        panel.add(createForm(), BorderLayout.EAST);
        return panel;
    }

    private JPanel createForm() {
        String[] labels = {"Mã sách *", "Tên sách *", "Thể loại", "Tác giả", "Nhà xuất bản",
            "Năm xuất bản", "Tổng số", "Còn lại", "Vị trí kệ"};
        JComponent[] inputs = {txtCode, txtTitle, cboCategory, cboAuthor, txtPublisher,
            txtYear, txtTotal, txtAvailable, txtLocation};
        JPanel fields = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 6, 4, 6);
        for (int i = 0; i < labels.length; i++) {
            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            fields.add(new JLabel(labels[i]), c);
            c.gridx = 1;
            c.weightx = 1;
            fields.add(inputs[i], c);
        }

        JButton add = new JButton("Thêm"), edit = new JButton("Sửa"),
                delete = new JButton("Xóa"), reset = new JButton("Làm mới");
        add.setBackground(PRIMARY);
        add.setForeground(Color.WHITE);
        add.addActionListener(e -> save(-1));
        edit.addActionListener(e -> {
            int row = selectedRow();
            if (row >= 0) save(row);
        });
        delete.addActionListener(e -> {
            int row = selectedRow();
            if (row >= 0 && JOptionPane.showConfirmDialog(this, "Xóa sách \"" + model.getValueAt(row, TITLE) + "\"?",
                    "Xác nhận xóa", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                model.removeRow(row);
                clearForm();
            }
        });
        reset.addActionListener(e -> {
            txtSearch.setText("");
            cboStatus.setSelectedIndex(0);
            clearForm();
        });
        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(reset);

        JPanel form = new JPanel(new BorderLayout(0, 12));
        form.setBorder(BorderFactory.createTitledBorder("Thông tin sách"));
        form.setPreferredSize(new Dimension(300, 0));
        form.add(fields, BorderLayout.NORTH);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.NORTH);
        form.add(bottom);
        return form;
    }

    private void applyFilter() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        String status = (String) cboStatus.getSelectedItem();
        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                boolean text = e.getStringValue(CODE).toLowerCase().contains(keyword)
                        || e.getStringValue(TITLE).toLowerCase().contains(keyword);
                return text && ("Tất cả".equals(status) || e.getStringValue(STATUS).equals(status));
            }
        });
    }

    private int selectedRow() {
        int view = table.getSelectedRow();
        if (view < 0) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một cuốn sách trong bảng.");
            return -1;
        }
        return table.convertRowIndexToModel(view);
    }

    /** row = -1: thêm mới, ngược lại: sửa dòng đó. */
    private void save(int row) {
        String code = txtCode.getText().trim(), title = txtTitle.getText().trim();
        if (code.isEmpty() || title.isEmpty()) {
            warn("Vui lòng nhập mã sách và tên sách.");
            return;
        }
        for (int i = 0; i < model.getRowCount(); i++) {
            if (i != row && code.equalsIgnoreCase((String) model.getValueAt(i, CODE))) {
                warn("Mã sách " + code + " đã tồn tại.");
                return;
            }
        }
        if (cboCategory.getSelectedItem() == null || cboAuthor.getSelectedItem() == null) {
            warn("Vui lòng chọn thể loại và tác giả.");
            return;
        }
        int year, total, available;
        try {
            year = Integer.parseInt(txtYear.getText().trim());
            total = Integer.parseInt(txtTotal.getText().trim());
            available = Integer.parseInt(txtAvailable.getText().trim());
        } catch (NumberFormatException ex) {
            warn("Năm xuất bản, tổng số và còn lại phải là số nguyên.");
            return;
        }
        if (year < 1 || year > java.time.Year.now().getValue() || available < 0 || available > total) {
            warn("Năm xuất bản không được ở tương lai, và 0 ≤ còn lại ≤ tổng số.");
            return;
        }
        Object[] values = {code, title, cboCategory.getSelectedItem(), cboAuthor.getSelectedItem(),
            txtPublisher.getText().trim(), year, total, available, txtLocation.getText().trim(),
            available > 0 ? IN_STOCK : OUT_OF_STOCK};
        if (row < 0) {
            model.addRow(values);
        } else {
            for (int i = 0; i < values.length; i++) model.setValueAt(values[i], row, i);
        }
        clearForm();
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Dữ liệu chưa hợp lệ", JOptionPane.WARNING_MESSAGE);
    }

    private void fillForm() {
        if (table.getSelectedRow() < 0) return;
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        JTextField[] texts = {txtCode, txtTitle, txtPublisher, txtYear, txtTotal, txtAvailable, txtLocation};
        int[] columns = {CODE, TITLE, PUBLISHER, YEAR, TOTAL, AVAILABLE, LOCATION};
        for (int i = 0; i < texts.length; i++) texts[i].setText(Objects.toString(model.getValueAt(row, columns[i]), ""));
        cboCategory.setSelectedItem(model.getValueAt(row, CATEGORY));
        cboAuthor.setSelectedItem(model.getValueAt(row, AUTHOR));
    }

    private void clearForm() {
        table.clearSelection();
        for (JTextField f : new JTextField[]{txtCode, txtTitle, txtPublisher, txtYear, txtTotal, txtAvailable, txtLocation}) {
            f.setText("");
        }
        cboCategory.setSelectedIndex(-1);
        cboAuthor.setSelectedIndex(-1);
    }

    private boolean isUsed(int column, String value) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (value.equals(model.getValueAt(i, column))) return true;
        }
        return false;
    }

    private void loadSampleData() {
        model.addRow(new Object[]{"S01", "Mắt Biếc", "Văn học", "Nguyễn Nhật Ánh", "Trẻ", 2018, 10, 7, "A1-01", IN_STOCK});
        model.addRow(new Object[]{"S02", "Chí Phèo", "Văn học", "Nam Cao", "Văn học", 2019, 8, 0, "A1-02", OUT_OF_STOCK});
        model.addRow(new Object[]{"S03", "Dế Mèn Phiêu Lưu Ký", "Thiếu nhi", "Tô Hoài", "Kim Đồng", 2020, 15, 12, "B2-01", IN_STOCK});
        model.addRow(new Object[]{"S04", "Truyện Kiều", "Văn học", "Nguyễn Du", "Văn học", 2022, 12, 12, "A2-03", IN_STOCK});
        model.addRow(new Object[]{"S05", "Lập Trình Java", "Công nghệ", "Đặng Thai Mai", "Giáo dục", 2024, 10, 0, "C1-04", OUT_OF_STOCK});
    }
}
