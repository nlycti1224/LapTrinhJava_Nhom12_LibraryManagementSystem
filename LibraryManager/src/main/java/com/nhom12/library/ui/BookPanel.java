package com.nhom12.library.ui;

import com.nhom12.library.dao.AuthorDAO;
import com.nhom12.library.dao.BookDAO;
import com.nhom12.library.dao.CategoryDAO;
import com.nhom12.library.model.Author;
import com.nhom12.library.model.Book;
import com.nhom12.library.model.Category;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/** Phân hệ Sách & Danh mục (Quest J12-03). Đã nối LibraryDB (J12-07). */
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
    private final BookDAO bookDAO = new BookDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final AuthorDAO authorDAO = new AuthorDAO();
    /** Cùng thứ tự với các dòng trong model. */
    private List<Book> books = new ArrayList<>();
    private boolean searchFailed;
    private final CategoryAuthorPanel catalogPanel = new CategoryAuthorPanel(this::reload);

    private final JTextField txtSearch = new JTextField(24);
    private final JComboBox<String> cboStatus = new JComboBox<>(new String[]{"Tất cả", IN_STOCK, OUT_OF_STOCK});
    private final JTextField txtCode = new JTextField(), txtTitle = new JTextField(),
            txtPublisher = new JTextField(), txtYear = new JTextField(), txtTotal = new JTextField(),
            txtAvailable = new JTextField(), txtLocation = new JTextField();
    private final JComboBox<Category> cboCategory = new JComboBox<>();
    private final JComboBox<Author> cboAuthor = new JComboBox<>();

    public BookPanel() {
        super(new BorderLayout());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Danh sách sách", createBookTab());
        tabs.addTab("Thể loại & Tác giả", catalogPanel);
        add(tabs);
        reload();
    }

    /** Tải lại thể loại, tác giả và sách từ database. */
    public void reload() {
        try {
            List<Category> categories = categoryDAO.getAll();
            List<Author> authors = authorDAO.getAll();
            cboCategory.removeAllItems();
            categories.forEach(cboCategory::addItem);
            cboAuthor.removeAllItems();
            authors.forEach(cboAuthor::addItem);
            catalogPanel.setData(categories, authors);
            loadBooks();
            clearForm();
        } catch (Exception ex) {
            warn(dbError(ex));
        }
    }

    private void loadBooks() {
        try {
            books = bookDAO.search(txtSearch.getText().trim(), (String) cboStatus.getSelectedItem());
            searchFailed = false;
            model.setRowCount(0);
            for (Book b : books) {
                model.addRow(new Object[]{b.getBookCode(), b.getTitle(), b.getCategoryName(), b.getAuthorName(),
                    b.getPublisher(), b.getPublishYear(), b.getTotalQty(), b.getAvailableQty(),
                    b.getLocation(), b.getStatus()});
            }
        } catch (Exception ex) {
            // chỉ báo một lần, không bật hộp thoại mỗi lần gõ phím
            if (!searchFailed) warn(dbError(ex));
            searchFailed = true;
        }
    }

    private JPanel createBookTab() {
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.add(new JLabel("Tìm mã/tên sách:"));
        filter.add(txtSearch);
        filter.add(new JLabel("Trạng thái:"));
        filter.add(cboStatus);
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { loadBooks(); }
            public void removeUpdate(DocumentEvent e) { loadBooks(); }
            public void changedUpdate(DocumentEvent e) { loadBooks(); }
        });
        cboStatus.addActionListener(e -> loadBooks());

        table.setAutoCreateRowSorter(true);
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
        add.addActionListener(e -> save(null));
        edit.addActionListener(e -> {
            Book book = selectedBook();
            if (book != null) save(book);
        });
        delete.addActionListener(e -> {
            Book book = selectedBook();
            if (book != null && JOptionPane.showConfirmDialog(this, "Xóa sách \"" + book.getTitle() + "\"?",
                    "Xác nhận xóa", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                try {
                    bookDAO.delete(book.getBookId());
                    loadBooks();
                    clearForm();
                } catch (SQLException ex) {
                    warn(ex.getErrorCode() == 547 ? "Không xóa được: sách đã có trong phiếu mượn."
                            : dbError(ex));
                } catch (Exception ex) {
                    warn(dbError(ex));
                }
            }
        });
        reset.addActionListener(e -> {
            txtSearch.setText("");
            cboStatus.setSelectedIndex(0);
            reload();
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

    private Book selectedBook() {
        int view = table.getSelectedRow();
        if (view < 0) {
            warn("Hãy chọn một cuốn sách trong bảng.");
            return null;
        }
        return books.get(table.convertRowIndexToModel(view));
    }

    /** old = null: thêm mới, ngược lại: sửa cuốn đó. */
    private void save(Book old) {
        String code = txtCode.getText().trim(), title = txtTitle.getText().trim();
        Category category = (Category) cboCategory.getSelectedItem();
        Author author = (Author) cboAuthor.getSelectedItem();
        if (code.isEmpty() || title.isEmpty() || category == null || author == null) {
            warn("Vui lòng nhập mã sách, tên sách, thể loại và tác giả.");
            return;
        }
        if (code.length() > 20 || title.length() > 200 || txtPublisher.getText().trim().length() > 120
                || txtLocation.getText().trim().length() > 50) {
            warn("Quá dài: mã sách tối đa 20 ký tự, tên sách 200, nhà xuất bản 120, vị trí kệ 50.");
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
        if (year < 1900 || year > java.time.Year.now().getValue()) {
            warn("Năm xuất bản phải từ 1900 đến năm hiện tại.");
            return;
        }
        if (total < 0 || available < 0 || available > total) {
            warn("Số lượng phải thỏa: 0 ≤ còn lại ≤ tổng số.");
            return;
        }
        String status = old != null && "Ngừng lưu hành".equals(old.getStatus()) ? old.getStatus()
                : available > 0 ? IN_STOCK : OUT_OF_STOCK;
        Book book = new Book(old == null ? 0 : old.getBookId(), code, title, category.getCategoryId(),
                author.getAuthorId(), txtPublisher.getText().trim(), year, total, available,
                txtLocation.getText().trim(), status);
        try {
            if (old == null) bookDAO.insert(book);
            else bookDAO.update(book);
            loadBooks();
            clearForm();
        } catch (IllegalArgumentException ex) {
            warn(ex.getMessage());
        } catch (SQLException ex) {
            warn(ex.getErrorCode() == 2627 || ex.getErrorCode() == 2601
                    ? "Mã sách " + code + " đã tồn tại." : dbError(ex));
        } catch (Exception ex) {
            warn(dbError(ex));
        }
    }

    /** Ghi chi tiết ra Output, trả về câu thông báo dễ hiểu cho thủ thư. */
    static String dbError(Exception ex) {
        ex.printStackTrace();
        return "Không thao tác được với database.\nHãy kiểm tra SQL Server đang chạy và cấu hình trong DBConnection.";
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
        Book book = books.get(row);
        for (int i = 0; i < cboCategory.getItemCount(); i++) {
            if (cboCategory.getItemAt(i).getCategoryId() == book.getCategoryId()) cboCategory.setSelectedIndex(i);
        }
        for (int i = 0; i < cboAuthor.getItemCount(); i++) {
            if (cboAuthor.getItemAt(i).getAuthorId() == book.getAuthorId()) cboAuthor.setSelectedIndex(i);
        }
    }

    private void clearForm() {
        table.clearSelection();
        for (JTextField f : new JTextField[]{txtCode, txtTitle, txtPublisher, txtYear, txtTotal, txtAvailable, txtLocation}) {
            f.setText("");
        }
        cboCategory.setSelectedIndex(-1);
        cboAuthor.setSelectedIndex(-1);
    }
}
