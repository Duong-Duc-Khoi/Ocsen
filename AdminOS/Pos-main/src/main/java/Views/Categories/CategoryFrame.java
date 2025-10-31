package Views.Categories;

import Controllers.CategoryController;
import DTO.Category;
import Utils.ComboItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryFrame extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JButton addButton, editButton, deleteButton, refreshButton;
    private CategoryController categoryController;
    private long selectedId = -1;
    private AddCategoryFrame addFrame;
    private EditCategoryFrame editFrame;

    public CategoryFrame() {
        categoryController = new CategoryController();
        initUI();
        loadCategories();
    }

    private void initUI() {
        setTitle("Quản lý danh mục");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Tiêu đề
        JLabel title = new JLabel("QUẢN LÝ DANH MỤC", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        add(title, BorderLayout.NORTH);

        // Bảng danh mục
        String[] columns = {"ID", "Tên danh mục", "Mô tả", "Trạng thái"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(30);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Panel nút CRUD
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        addButton = new JButton("+ Thêm mới");
        editButton = new JButton("Sửa");
        deleteButton = new JButton("Xóa");
        refreshButton = new JButton("Làm mới");

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Bắt sự kiện chọn dòng
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                selectedId = Integer.parseInt(table.getValueAt(table.getSelectedRow(), 0).toString());
            }
        });

        // Thêm
        addButton.addActionListener(e -> openAddFrame());

        // Sửa
        editButton.addActionListener(e -> openEditFrame());

        // Xóa
        deleteButton.addActionListener(this::deleteCategory);

        // Làm mới
        refreshButton.addActionListener(e -> loadCategories());
    }

    private void loadCategories() {
        try {
            tableModel.setRowCount(0);
            List<Category> list = categoryController.findAllCategory();
            for (Category c : list) {
                tableModel.addRow(new Object[]{
                        c.getId(),
                        c.getName(),
                        c.getDescription(),
                        c.isStatus()
                });
            }
            selectedId = -1;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh mục: " + ex.getMessage());
        }
    }

    private void openAddFrame() {
        if (addFrame != null && addFrame.isDisplayable()) {
            addFrame.dispose();
        }
        addFrame = new AddCategoryFrame(this);
        addFrame.setVisible(true);
    }

    private void openEditFrame() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Hãy chọn 1 danh mục để sửa!");
            return;
        }
        if (editFrame != null && editFrame.isDisplayable()) {
            editFrame.dispose();
        }
        editFrame = new EditCategoryFrame(this, selectedId);
        editFrame.setVisible(true);
    }

    private void deleteCategory(ActionEvent e) {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Hãy chọn 1 danh mục để xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa danh mục này?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                categoryController.deleteCategory(selectedId);
                JOptionPane.showMessageDialog(this, "Xóa thành công!");
                loadCategories();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi xóa: " + ex.getMessage());
            }
        }
    }

    // Hàm reload lại khi thêm/sửa xong
    public void reloadTable() {
        loadCategories();
    }
}
