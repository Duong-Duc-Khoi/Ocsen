package Views.Supplier;

import Controllers.SupplierController;
import DTO.Supplier;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

public class SupplierFrame extends JFrame {

    private JTable table;
    private DefaultTableModel supplierModel;
    private JButton createButton, editButton, deleteButton, refreshButton;
    private SupplierController supplierController;
    private long selectedSupplierId = -1;

    public SupplierFrame() {
        supplierController = new SupplierController();

        setTitle("Quản lý Nhà cung cấp");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ======= Title =======
        JLabel titleLabel = new JLabel("Danh sách nhà cung cấp", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        add(titleLabel, BorderLayout.NORTH);

        // ======= Table =======
        String[] columnNames = {"ID", "Tên nhà cung cấp", "Số điện thoại", "Email", "Địa chỉ", "Trạng thái"};
        supplierModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(supplierModel);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // ======= Button Panel =======
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        createButton = new JButton("Thêm");
        editButton = new JButton("Sửa");
        deleteButton = new JButton("Xóa");
        refreshButton = new JButton("Làm mới");

        buttonPanel.add(createButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // ======= Load dữ liệu =======
        loadAllSuppliers();

        // ======= Event =======
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    selectedSupplierId = (long) supplierModel.getValueAt(row, 0);
                }
            }
        });

        createButton.addActionListener(e -> {
            AddSupplierFrame addFrame = new AddSupplierFrame(SupplierFrame.this);
            addFrame.setVisible(true);
        });

        editButton.addActionListener(e -> {
            if (selectedSupplierId == -1) {
                JOptionPane.showMessageDialog(null, "Vui lòng chọn 1 nhà cung cấp!");
                return;
            }
            EditSupplierFrame editFrame = null;
            try {
                editFrame = new EditSupplierFrame(SupplierFrame.this, selectedSupplierId);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
            editFrame.setVisible(true);
        });

        deleteButton.addActionListener(e -> {
            if (selectedSupplierId == -1) {
                JOptionPane.showMessageDialog(null, "Vui lòng chọn 1 nhà cung cấp để xóa!");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc chắn muốn xóa nhà cung cấp này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    supplierController.deleteSupplier(selectedSupplierId, 1);
                    JOptionPane.showMessageDialog(null, "Xóa thành công!");
                    loadAllSuppliers();
                    selectedSupplierId = -1;
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null, "Lỗi khi xóa: " + ex.getMessage());
                }
            }
        });

        refreshButton.addActionListener((ActionEvent e) -> loadAllSuppliers());
    }

    public void loadAllSuppliers() {
        try {
            ArrayList<Supplier> suppliers = supplierController.findAllSupplier();
            supplierModel.setRowCount(0);
            for (Supplier supplier : suppliers) {
                supplierModel.addRow(new Object[]{
                        supplier.getId(),
                        supplier.getName(),
                        supplier.getPhone(),
                        supplier.getEmail(),
                        supplier.getAddress(),
                        supplier.isStatus()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Lỗi khi tải danh sách: " + ex.getMessage());
        }
    }

}
