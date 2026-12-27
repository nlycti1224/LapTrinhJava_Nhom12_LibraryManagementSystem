package com.nhom12.library.ui;

import com.nhom12.library.dao.AuthorDAO;
import com.nhom12.library.dao.CategoryDAO;
import com.nhom12.library.model.Author;
import com.nhom12.library.model.Category;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.function.ToIntFunction;
import javax.swing.*;

/** Thêm/Sửa/Xóa Thể loại & Tác giả trong LibraryDB. */
public class CategoryAuthorPanel extends JPanel {

    private interface DbAction { void run() throws Exception; }
    private interface Rename { void run(int id, String name) throws Exception; }
    private interface Insert { void run(String name) throws Exception; }
    private interface Delete { void run(int id) throws Exception; }

    private final DefaultListModel<Category> categories = new DefaultListModel<>();
    private final DefaultListModel<Author> authors = new DefaultListModel<>();
    private final Runnable onChange;

    public CategoryAuthorPanel(Runnable onChange) {
        super(new GridLayout(1, 2, 16, 0));
        this.onChange = onChange;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        CategoryDAO c = new CategoryDAO();
        AuthorDAO a = new AuthorDAO();
        add(createList("Thể loại", categories, Category::getCategoryId, 100, c::insert, c::update, c::delete));
        add(createList("Tác giả", authors, Author::getAuthorId, 120, a::insert, a::update, a::delete));
    }

    public void setData(List<Category> newCategories, List<Author> newAuthors) {
        categories.clear();
        newCategories.forEach(categories::addElement);
        authors.clear();
        newAuthors.forEach(authors::addElement);
    }

    private <T> JPanel createList(String name, DefaultListModel<T> model, ToIntFunction<T> id, int maxLength,
                                  Insert insert, Rename rename, Delete delete) {
        JList<T> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(28);

        JButton btnAdd = new JButton("Thêm"), btnEdit = new JButton("Sửa"), btnDelete = new JButton("Xóa");
        btnAdd.addActionListener(e -> {
            String value = JOptionPane.showInputDialog(this, "Tên " + name.toLowerCase() + " mới:");
            if (value != null && !value.isBlank()) {
                if (valid(model, null, value.trim(), maxLength)) run(() -> insert.run(value.trim()));
            }
        });
        btnEdit.addActionListener(e -> {
            T item = list.getSelectedValue();
            if (item == null) { warn("Hãy chọn một dòng để sửa."); return; }
            String value = JOptionPane.showInputDialog(this, "Tên mới:", item.toString());
            if (value != null && !value.isBlank()) {
                if (valid(model, item, value.trim(), maxLength)) run(() -> rename.run(id.applyAsInt(item), value.trim()));
            }
        });
        btnDelete.addActionListener(e -> {
            T item = list.getSelectedValue();
            if (item == null) { warn("Hãy chọn một dòng để xóa."); return; }
            if (JOptionPane.showConfirmDialog(this, "Xóa \"" + item + "\"?", "Xác nhận",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                run(() -> delete.run(id.applyAsInt(item)));
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(btnAdd);
        buttons.add(btnEdit);
        buttons.add(btnDelete);
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createTitledBorder(name));
        panel.add(new JScrollPane(list));
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private <T> boolean valid(DefaultListModel<T> model, T current, String value, int maxLength) {
        if (value.length() > maxLength) {
            warn("Tên tối đa " + maxLength + " ký tự.");
            return false;
        }
        for (int i = 0; i < model.size(); i++) {
            if (model.get(i) != current && model.get(i).toString().equalsIgnoreCase(value)) {
                warn("Tên này đã có.");
                return false;
            }
        }
        return true;
    }

    private void run(DbAction action) {
        try {
            action.run();
            onChange.run();
        } catch (SQLException ex) {
            int code = ex.getErrorCode();
            warn(code == 547 ? "Không xóa được: đang có sách dùng mục này."
                    : code == 2627 || code == 2601 ? "Tên này đã có." : BookPanel.dbError(ex));
        } catch (Exception ex) {
            warn(BookPanel.dbError(ex));
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}
