package Views.Statistical;

import Controllers.SalesController;
import DTO.SalesModel;
import DTO.SalesModel.SalesData;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class SalesView extends JFrame {
    private JTable salesTable;
    private JScrollPane tableScrollPane;
    private JComboBox<String> yearComboBox;
    private JComboBox<String> monthComboBox;
    private JButton updateButton;
    private TableRowSorter<DefaultTableModel> sorter;
    private SalesModel model;
    private SalesController controller;

    public SalesView() {
        super("Thống kê sản phẩm đã bán");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1200, 600);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        Font uiFont = new Font("Segoe UI", Font.PLAIN, 14);
        UIManager.put("Label.font", uiFont);
        UIManager.put("Button.font", uiFont);
        UIManager.put("ComboBox.font", uiFont);
        UIManager.put("Table.font", uiFont);
        UIManager.put("TableHeader.font", uiFont);
        UIManager.put("TextField.font", uiFont);

        // Panel điều khiển
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ComboBox cho năm
        yearComboBox = new JComboBox<>();
        yearComboBox.setFont(uiFont);
        yearComboBox.addItem("All");

        controlPanel.add(new JLabel("Năm:"));
        controlPanel.add(yearComboBox);

        // ComboBox cho tháng
        monthComboBox = new JComboBox<>();
        monthComboBox.setFont(uiFont);
        monthComboBox.addItem("All");
        for (int i = 1; i <= 12; i++) {
            monthComboBox.addItem(String.format("%02d", i));
        }
        controlPanel.add(new JLabel("Tháng:"));
        controlPanel.add(monthComboBox);

        // Nút cập nhật
        updateButton = new JButton("Tải thống kê");
        updateButton.setFont(uiFont);
        controlPanel.add(updateButton);

        add(controlPanel, BorderLayout.NORTH);

        // Tạo bảng
        String[] columnNames = {"Tên sản phẩm", "Tháng/Năm", "Số lượng"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 2) return Integer.class;
                return String.class;
            }
        };

        salesTable = new JTable(tableModel);
        salesTable.setFont(uiFont);
        salesTable.setRowHeight(24);
        salesTable.getTableHeader().setFont(uiFont);


        // Thêm sorter để hỗ trợ sắp xếp
        sorter = new TableRowSorter<>(tableModel);
        salesTable.setRowSorter(sorter);

        tableScrollPane = new JScrollPane(salesTable);
        tableScrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        add(tableScrollPane, BorderLayout.CENTER);

        this.model = new SalesModel();
        this.controller = new SalesController(model, this);
    }

    // Cập nhật danh sách năm
    public void setYears(List<String> years) {
        yearComboBox.removeAllItems();
        yearComboBox.addItem("All");
        for (String year : years) {
            yearComboBox.addItem(year);
        }
    }

    // Cập nhật dữ liệu bảng
    public void updateTable(List<SalesData> salesData) {
        DefaultTableModel tableModel = (DefaultTableModel) salesTable.getModel();
        tableModel.setRowCount(0);

        for (SalesData data : salesData) {
            tableModel.addRow(new Object[]{
                    data.getProductName(),
                    data.getMonthYear(),
                    data.getQuantity()
            });
        }

        if (salesData.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Getter cho ComboBox và Button
    public JComboBox<String> getYearComboBox() { return yearComboBox; }
    public JComboBox<String> getMonthComboBox() { return monthComboBox; }
    public JButton getUpdateButton() { return updateButton; }
}
