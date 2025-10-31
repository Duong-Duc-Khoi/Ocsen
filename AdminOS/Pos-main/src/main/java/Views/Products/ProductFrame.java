package Views.Products;

import Controllers.ProductController;
import DTO.ApiResponse;
import DTO.Product;
import Utils.PaginationPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class ProductFrame extends JFrame {

    private final ProductController productController = new ProductController();
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton searchButton, refreshButton, addButton, editButton;
    private PaginationPanel paginationPanel;

    private int currentPage = 1; // ✅ Bắt đầu từ trang 1
    private int pageSize = 2;
    private int totalPages = 1;

    public ProductFrame() {
        setTitle("Quản lý sản phẩm");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- HEADER ---
        JLabel title = new JLabel("Quản lý sản phẩm", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        add(title, BorderLayout.NORTH);

        // --- SEARCH PANEL ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(25);
        searchField.setFont(new Font("Arial", Font.PLAIN, 15));
        searchButton = new JButton("Tìm kiếm");
        refreshButton = new JButton("Làm mới");
        addButton = new JButton("+ Thêm sản phẩm");
        editButton = new JButton("✏️ Sửa sản phẩm");

        topPanel.add(new JLabel("Tên sản phẩm:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(refreshButton);
        topPanel.add(addButton);
        topPanel.add(editButton);

        add(topPanel, BorderLayout.NORTH);

        // --- TABLE ---
        String[] columnNames = {
                "ID", "Tên sản phẩm", "Giá", "Giá KM",
                "Tồn kho", "Danh mục", "Nhà cung cấp", "Trạng thái"
        };

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setRowHeight(28);
        productTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 15));
        productTable.setFont(new Font("Arial", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(productTable);
        add(scrollPane, BorderLayout.CENTER);

        // --- PAGINATION PANEL ---
        paginationPanel = new PaginationPanel(e -> {
            if ("prev".equals(e.getActionCommand()) && currentPage > 1) {
                currentPage--;
                loadProducts();
            } else if ("next".equals(e.getActionCommand()) && currentPage < totalPages) {
                currentPage++;
                loadProducts();
            }
        });
        add(paginationPanel, BorderLayout.SOUTH);

        // --- ACTIONS ---
        searchButton.addActionListener(this::onSearch);
        refreshButton.addActionListener(e -> reloadTable());
        addButton.addActionListener(e -> {
            AddProductFrame addFrame = new AddProductFrame(ProductFrame.this);
            addFrame.setVisible(true);
        });
        editButton.addActionListener(e -> onEditProduct());

        loadProducts();
    }

    // ====== ACTION METHODS ======
    private void onSearch(ActionEvent e) {
        currentPage = 1;
        loadProducts();
    }

    public void reloadTable() {
        currentPage = 1;
        searchField.setText("");
        loadProducts();
    }

    private void onEditProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần sửa!");
            return;
        }

        Long productId = ((Number) tableModel.getValueAt(selectedRow, 0)).longValue();
        Product product = productController.findOneProduct(productId);

        if (product == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm!");
            return;
        }

        EditProductFrame editFrame = new EditProductFrame(this, product.getId());
        editFrame.setVisible(true);
    }

    // ====== LOAD DATA ======
    private void loadProducts() {
        try {
            String keyword = searchField.getText().trim();
            ApiResponse<List<Product>> response = productController.loadFilteredProducts(keyword, currentPage, pageSize);
            List<Product> productList = response.getData();
            totalPages = response.getMeta().getTotalPages();
            paginationPanel.update(currentPage, totalPages);
            tableModel.setRowCount(0);

            for (Product p : productList) {
                tableModel.addRow(new Object[]{
                        p.getId(),
                        p.getName(),
                        p.getPrice(),
                        p.getDiscountPrice(),
                        p.getStock(),
                        p.getCategoryName() != null ? p.getCategoryName() : "—",
                        p.getSupplierName() != null ? p.getSupplierName() : "—",
                        (p.getDeleted() != null && p.getDeleted()) ? "Đã xóa" : "Hoạt động"
                });
            }

            // --- Cập nhật pagination từ meta ---
            totalPages = response.getMeta().getTotalPages();
            if (totalPages < 1) totalPages = 1;
            if (currentPage < 1) currentPage = 1;
            if (currentPage > totalPages) currentPage = totalPages;

            paginationPanel.update(currentPage, totalPages);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi tải danh sách sản phẩm!");
        }
    }

}
