package Views.Blog;

import Controllers.BlogStaffController;
import DTO.Blog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BlogStaffView extends JFrame {
    private JTable table = new JTable();
    private DefaultTableModel tableModel;
    private BlogStaffController controller;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public BlogStaffView() {
        setTitle("Phân công nhiệm vụ nhân viên");
        setSize(800, 500);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        Font uiFont = new Font("Segoe UI", Font.PLAIN, 14);
        UIManager.put("Label.font", uiFont);
        UIManager.put("Button.font", uiFont);
        UIManager.put("TextField.font", uiFont);
        UIManager.put("Table.font", uiFont);
        UIManager.put("TableHeader.font", uiFont);
        controller = new BlogStaffController();

        // Bảng hiển thị
        tableModel = new DefaultTableModel(new String[]{"Mã", "Nhiệm Vụ", "Nội dung", "Người phân công", "Ngày tạo", "Ngày cập nhật", "Đã hoàn thành"}, 0);
        table.setModel(tableModel);
        table.setRowHeight(25);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton btnViewDetails = new JButton("Xem chi tiết");
        JButton btnSort = new JButton("Sắp xếp");
        JButton btnReset = new JButton("Làm mới");
        JTextField txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("Tìm kiếm");

        String keyword = txtSearch.getText().trim();
        btnViewDetails.addActionListener(e -> viewDetails());
        btnSearch.addActionListener(e -> searchBlog(keyword));
        btnSort.addActionListener(e -> sortBlogs());
        btnReset.addActionListener(e -> refreshAll());

        buttonPanel.add(btnViewDetails);
        buttonPanel.add(btnSort);
        buttonPanel.add(btnReset);
        buttonPanel.add(new JLabel("Từ khóa:"));
        buttonPanel.add(txtSearch);
        buttonPanel.add(btnSearch);
        add(buttonPanel, BorderLayout.SOUTH);

        loadTable(controller.loadAllBlogs());

    }

    private void searchBlog(String keyword) {
        controller.searchBlog(keyword);
        return;
    }

    private void sortBlogs() {
        controller.sortBlogs();
        return;
    }

    private void refreshAll() {
        loadTable(controller.loadAllBlogs());
        return;
    }

    private void viewDetails() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hàng để xem chi tiết.");
            return;
        }

        int id = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        String title = tableModel.getValueAt(selectedRow, 1).toString();
        String content = tableModel.getValueAt(selectedRow, 2).toString();
        String author = tableModel.getValueAt(selectedRow, 3).toString();
        String createdAt = tableModel.getValueAt(selectedRow, 4).toString();
        String updatedAt = tableModel.getValueAt(selectedRow, 5).toString();
        String published = tableModel.getValueAt(selectedRow, 6).toString();

        JTextArea txtDetails = new JTextArea(10, 40);
        txtDetails.setText(
                "Mã: " + id + "\n" +
                        "Tiêu đề: " + title + "\n" +
                        "Nội dung: " + content + "\n" +
                        "Người phân công: " + author + "\n" +
                        "Ngày tạo: " + createdAt + "\n" +
                        "Ngày cập nhật: " + updatedAt + "\n" +
                        "Trạng thái: " + published
        );
        txtDetails.setEditable(false);
        txtDetails.setLineWrap(true);
        txtDetails.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(txtDetails);
        scrollPane.setPreferredSize(new Dimension(500, 300));

        JOptionPane.showMessageDialog(this, scrollPane, "Chi tiết Blog", JOptionPane.INFORMATION_MESSAGE);
    }


    public void loadTable(List<Blog> blogs) {
        tableModel.setRowCount(0);
        for (Blog blog : blogs) {
            tableModel.addRow(new Object[]{
                    blog.getId(),
                    blog.getTitle(),
                    blog.getContent(),
                    blog.getAuthor(),
                    blog.getCreatedAt() != null ? blog.getCreatedAt().format(DATE_FORMATTER) : "",
                    blog.getUpdatedAt() != null ? blog.getUpdatedAt().format(DATE_FORMATTER) : "",
                    blog.getIsPublished() ? "Hoàn thành" : "Chưa"
            });
        }
    }
}
