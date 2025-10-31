package Views.Statistical;

import Controllers.InventoryListController;
import DTO.InventoryListModel;
import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class InventoryListView extends JFrame {
    private JTable productTable;
    private JScrollPane scrollPane;
    private JButton refreshButton;
    private JButton searchButton;
    private JTextField searchField;
    private InventoryListModel model;
    private InventoryListController controller;

    public InventoryListView() {
        super("Thống kê hàng tồn");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Font uiFont = new Font("Segoe UI", Font.PLAIN, 14);
        UIManager.put("Label.font", uiFont);
        UIManager.put("Button.font", uiFont);
        UIManager.put("TextField.font", uiFont);
        UIManager.put("Table.font", uiFont);
        UIManager.put("TableHeader.font", uiFont);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        searchField = new JTextField(20);
        searchField.setFont(uiFont);

        searchButton = new JButton("Tìm kiếm");
        refreshButton = new JButton("Làm mới");

        controlPanel.add(new JLabel("Tìm sản phẩm:"));
        controlPanel.add(searchField);
        controlPanel.add(searchButton);
        controlPanel.add(refreshButton);

        add(controlPanel, BorderLayout.NORTH);

        // Bảng hiển thị dữ liệu
        productTable = new JTable(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"Tên sản phẩm", "Ngày tạo", "Số lượng"}
        ));
        productTable.setFont(uiFont);
        productTable.setRowHeight(24);
        productTable.getTableHeader().setFont(uiFont);

        scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        add(scrollPane, BorderLayout.CENTER);

        this.model = new InventoryListModel();
        this.controller = new InventoryListController(model, this);
    }

    // Cập nhật bảng
    public void updateTable(List<InventoryListModel.ProductData> productDataList) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) productTable.getModel();
        model.setRowCount(0); // Clear old data

        for (InventoryListModel.ProductData data : productDataList) {
            model.addRow(new Object[]{
                    data.getProductName(),
                    data.getCreatedAt() != null ? dateFormat.format(data.getCreatedAt()) : "N/A",
                    data.getQuantity()
            });
        }

        if (productDataList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Getter cho controller
    public JButton getRefreshButton() { return refreshButton; }
    public JButton getSearchButton() { return searchButton; }
    public JTextField getSearchField() { return searchField; }
}
