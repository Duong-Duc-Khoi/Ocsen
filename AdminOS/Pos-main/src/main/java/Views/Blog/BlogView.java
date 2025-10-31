package Views.Blog;

import Controllers.BlogController;
import DTO.Blog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BlogView extends JFrame {
    private JTable table = new JTable();
    private DefaultTableModel tableModel;
    private BlogController controller;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public BlogView() {
        setTitle("Quản lý Nhiệm Vụ");
        setSize(1200, 500);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        controller = new BlogController(this);

        // Bảng hiển thị
        tableModel = new DefaultTableModel(new String[]{"Mã", "Nhiệm Vụ", "Nội dung", "Người phân công", "Ngày tạo", "Ngày cập nhật", "Đã hoàn thành"}, 0);
        table.setModel(tableModel);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Các nút chức năng
        JPanel buttonPanel = new JPanel();
        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Cập nhật");
        JButton btnDelete = new JButton("Xóa");
        JButton btnViewDetails = new JButton("Xem chi tiết");
        JButton btnSort = new JButton("Sắp xếp");
        JButton btnReset = new JButton("Làm mới");
        JTextField txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("Tìm kiếm");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnViewDetails);
        buttonPanel.add(btnSort);
        buttonPanel.add(btnReset);
        buttonPanel.add(new JLabel("Từ khóa:"));
        buttonPanel.add(txtSearch);
        buttonPanel.add(btnSearch);
        add(buttonPanel, BorderLayout.SOUTH);

        // Các sự kiện
        btnAdd.addActionListener(e -> openAddForm());
        btnUpdate.addActionListener(e -> openUpdateForm());
        btnDelete.addActionListener(e -> deleteSelectedRows());
        btnViewDetails.addActionListener(e -> viewDetails());
        btnSearch.addActionListener(e -> controller.searchBlog(txtSearch.getText().trim()));
        btnSort.addActionListener(e -> controller.sortBlogs());
        btnReset.addActionListener(e -> controller.reset());
        loadTable(controller.loadAllBlogs());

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

    private void openAddForm() {
        JTextField txtTitle = new JTextField(30);
        JTextArea txtContent = new JTextArea(8, 30);
        JTextField txtAuthor = new JTextField(30);
        txtAuthor.setEditable(false);
        JCheckBox chkPublished = new JCheckBox("Đã hoàn thành");

        txtContent.setLineWrap(true);
        txtContent.setWrapStyleWord(true);
        txtContent.setPreferredSize(new Dimension(500, 120));
        JScrollPane contentScrollPane = new JScrollPane(txtContent);
        contentScrollPane.setPreferredSize(new Dimension(500, 120));

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new JLabel("Nhiệm vụ:"));
        panel.add(txtTitle);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Nội dung:"));
        panel.add(contentScrollPane);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Người phân công"));
        panel.add(txtAuthor);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Đã hoàn thành:"));
        panel.add(chkPublished);

        int result = JOptionPane.showConfirmDialog(this, panel, "Thêm nhiệm vụ", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            controller.addBlog(txtTitle.getText(), txtContent.getText(), txtAuthor.getText(), chkPublished.isSelected());
            JOptionPane.showMessageDialog(this, "Thêm nhiệm vụ thành công!");
        }
    }

    private void openUpdateForm() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hàng để cập nhật.");
            return;
        }

        int id = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        String currentTitle = tableModel.getValueAt(selectedRow, 1).toString();
        String currentContent = tableModel.getValueAt(selectedRow, 2).toString();
        String currentAuthor = tableModel.getValueAt(selectedRow, 3).toString();
        boolean currentPublished = tableModel.getValueAt(selectedRow, 6).toString().equals("Có");

        JTextField txtTitle = new JTextField(currentTitle, 30);
        JTextArea txtContent = new JTextArea(currentContent, 8, 30);
        JTextField txtAuthor = new JTextField(currentAuthor, 30);
        JCheckBox chkPublished = new JCheckBox("Đã hoàn thành", currentPublished);

        txtContent.setLineWrap(true);
        txtContent.setWrapStyleWord(true);
        txtContent.setPreferredSize(new Dimension(500, 120));
        JScrollPane contentScrollPane = new JScrollPane(txtContent);
        contentScrollPane.setPreferredSize(new Dimension(500, 120));

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new JLabel("Nhiệm vụ:"));
        panel.add(txtTitle);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Nội dung:"));
        panel.add(contentScrollPane);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Tác giả:"));
        panel.add(txtAuthor);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Đã hoàn thành:"));
        panel.add(chkPublished);

        int result = JOptionPane.showConfirmDialog(this, panel, "Cập nhật Nhiệm vụ", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            controller.updateBlog(id, txtTitle.getText(), txtContent.getText(), txtAuthor.getText(), chkPublished.isSelected());
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
        }
    }

    private void deleteSelectedRows() {
        int[] selectedRows = table.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn ít nhất một hàng để xóa.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa " + selectedRows.length + " mục đã chọn?", "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        for (int i = selectedRows.length - 1; i >= 0; i--) {
            int id = Integer.parseInt(tableModel.getValueAt(selectedRows[i], 0).toString());
            controller.deleteBlog(id);
        }

        JOptionPane.showMessageDialog(this, "Đã xóa thành công!");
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
}