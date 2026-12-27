package com.nhom12.library.ui;

import java.awt.*;
import java.util.function.Predicate;
import javax.swing.*;

/** Quản lý nhanh Thể loại & Tác giả (dữ liệu giả lập, J12-07 sẽ nối DB). */
public class CategoryAuthorPanel extends JPanel {

    public CategoryAuthorPanel(DefaultComboBoxModel<String> categories, DefaultComboBoxModel<String> authors,
                               Predicate<String> categoryInUse, Predicate<String> authorInUse) {
        super(new GridLayout(1, 2, 16, 0));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(createList("Thể loại", categories, categoryInUse));
        add(createList("Tác giả", authors, authorInUse));
    }

    private JPanel createList(String name, DefaultComboBoxModel<String> model, Predicate<String> inUse) {
        JList<String> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(28);

        JButton add = new JButton("Thêm");
        JButton delete = new JButton("Xóa");
        add.addActionListener(e -> {
            String value = JOptionPane.showInputDialog(this, "Tên " + name.toLowerCase() + " mới:");
            if (value == null || value.isBlank()) return;
            for (int i = 0; i < model.getSize(); i++) {
                if (model.getElementAt(i).equalsIgnoreCase(value.trim())) {
                    JOptionPane.showMessageDialog(this, name + " này đã có.");
                    return;
                }
            }
            model.addElement(value.trim());
        });
        delete.addActionListener(e -> {
            String value = list.getSelectedValue();
            if (value == null) {
                JOptionPane.showMessageDialog(this, "Hãy chọn một dòng để xóa.");
            } else if (inUse.test(value)) {
                JOptionPane.showMessageDialog(this, "Không xóa được: đang có sách dùng \"" + value + "\".");
            } else {
                model.removeElement(value);
            }
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(add);
        buttons.add(delete);
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createTitledBorder(name));
        panel.add(new JScrollPane(list));
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }
}
