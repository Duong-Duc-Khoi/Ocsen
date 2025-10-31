package Views.Sales;

import Controllers.InvoiceController;
import DTO.Customer;
import DTO.Sales.Invoice;
import DTO.Sales.InvoiceItem;
import Utils.DateRenderer;
import Utils.ExcelExporter;
import Utils.FormatVND;
import com.toedter.calendar.JDateChooser;

import javax.swing.JFileChooser;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class InvoiceSearchFrame extends JFrame {
    private static final Color PRIMARY_BUTTON_COLOR = new Color(0, 123, 255);

    private JTable tblInvoices;
    private DefaultTableModel tblModel;
    private JDateChooser dateChooserFrom;
    private JDateChooser dateChooserTo;
    private JTextField txtKeyword;
    private JButton btnSearch;
    private JButton btnReset;
    private JButton btnExport;
    private int currentPage = 1;
    private int rowsPerPage = 24;
    private int totalPages = 1;
    private List<Invoice> allInvoices;
    private JLabel lblPageInfo;
    private JButton btnPrevPage, btnNextPage;

    private final InvoiceController invoiceController;

    public InvoiceSearchFrame() {
        invoiceController = new InvoiceController(this);

        setTitle("Tra cứu hóa đơn");
        setSize(1300, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Từ khóa (ID/Khách hàng/SDT/Nhân viên):"));
        txtKeyword = new JTextField(15);
        txtKeyword.setFont(new Font("Arial", Font.PLAIN, 14));
        searchPanel.add(txtKeyword);

        searchPanel.add(new JLabel("Từ ngày (dd/MM/yyyy):"));
        dateChooserFrom = new JDateChooser();
        dateChooserFrom.setPreferredSize(new Dimension(200, 20));
        dateChooserFrom.setDateFormatString("dd/MM/yyyy");
        dateChooserFrom.setFont(new Font("Arial", Font.PLAIN, 14));
        searchPanel.add(dateChooserFrom);

        searchPanel.add(new JLabel("Đến ngày (dd/MM/yyyy):"));
        dateChooserTo = new JDateChooser();
        dateChooserTo.setPreferredSize(new Dimension(200, 20));
        dateChooserTo.setDateFormatString("dd/MM/yyyy");
        dateChooserTo.setFont(new Font("Arial", Font.PLAIN, 14));
        searchPanel.add(dateChooserTo);

        btnSearch = new JButton("Tìm");
        styleButton(btnSearch, PRIMARY_BUTTON_COLOR);
        searchPanel.add(btnSearch);

        btnReset = new JButton("Làm mới");
        styleButton(btnReset, PRIMARY_BUTTON_COLOR);
        searchPanel.add(btnReset);

        btnExport = new JButton("Xuất Excel");
        styleButton(btnExport, PRIMARY_BUTTON_COLOR);
        searchPanel.add(btnExport);

        add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Ngày tạo", "Khách hàng", "SĐT", "Nhân viên", "Tổng tiền", "Phương thức", "Trạng thái"};
        tblModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblInvoices = new JTable(tblModel);
        tblInvoices.setAutoCreateRowSorter(true);
        tblInvoices.setRowHeight(30);
        tblInvoices.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tblInvoices.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        tblInvoices.getColumnModel().getColumn(1).setCellRenderer(new DateRenderer());

        add(new JScrollPane(tblInvoices), BorderLayout.CENTER);

        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        btnPrevPage = new JButton("<");
        btnNextPage = new JButton(">");
        lblPageInfo = new JLabel("Trang 1/1");

        styleButton(btnPrevPage, PRIMARY_BUTTON_COLOR);
        styleButton(btnNextPage, PRIMARY_BUTTON_COLOR);
        lblPageInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));

        paginationPanel.add(btnPrevPage);
        paginationPanel.add(lblPageInfo);
        paginationPanel.add(btnNextPage);

        add(paginationPanel, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> {
            String keyword = txtKeyword.getText().trim();
            Date fromDate = dateChooserFrom.getDate();
            Date toDate = dateChooserTo.getDate();
            invoiceController.search(keyword, fromDate, toDate);
        });

        btnReset.addActionListener(e -> invoiceController.reset());

        btnExport.addActionListener(e -> {
            Object[] options = {"Trang hiện tại", "Tất cả"};
            int choice = JOptionPane.showOptionDialog(
                    this,
                    "Bạn muốn xuất dữ liệu trang hiện tại hay toàn bộ?",
                    "Chọn dữ liệu xuất Excel",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            if (choice == JOptionPane.CLOSED_OPTION) return;

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Chọn nơi lưu Excel");
            int userSelection = fileChooser.showSaveDialog(this);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.endsWith(".xlsx")) {
                    filePath += ".xlsx";
                }

                if (choice == 0) {
                    ExcelExporter.exportTableToExcel(tblInvoices, filePath);
                } else {
                    ExcelExporter.exportInvoicesToExcel(allInvoices, filePath);
                }
            }
        });

        tblInvoices.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblInvoices.getSelectedRow();
                if (selectedRow != -1) {
                    int modelRow = tblInvoices.convertRowIndexToModel(selectedRow);
                    int invoiceId = (int) tblModel.getValueAt(modelRow, 0);
                    invoiceController.showInvoiceDetail(invoiceId);
                }
            }
        });

        invoiceController.search("", null, null);

        btnPrevPage.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                loadTablePage();
            }
        });

        btnNextPage.addActionListener(e -> {
            if (currentPage < totalPages) {
                currentPage++;
                loadTablePage();
            }
        });

    }

    public void updateTable(List<Invoice> invoices) {
        this.allInvoices = invoices != null ? invoices : List.of();
        currentPage = 1;
        totalPages = (int) Math.ceil((double) allInvoices.size() / rowsPerPage);
        loadTablePage();
    }

    private void loadTablePage() {
        tblModel.setRowCount(0);
        if (allInvoices == null || allInvoices.isEmpty()) {
            lblPageInfo.setText("Trang 0/0");
            return;
        }

        int start = (currentPage - 1) * rowsPerPage;
        int end = Math.min(start + rowsPerPage, allInvoices.size());
        List<Invoice> pageData = allInvoices.subList(start, end);

        for (Invoice inv : pageData) {
            tblModel.addRow(new Object[]{
                    inv.getId(),
                    inv.getCreatedAt(),
                    inv.getCustomerName() != null ? inv.getCustomerName() : "Khách lẻ",
                    inv.getCustomerPhone() != null ? inv.getCustomerPhone() : "Không có",
                    inv.getStaffName() != null ? inv.getStaffName() : "Không xác định",
                    FormatVND.format(inv.getFinalAmount()),
                    inv.getPaymentMethod() != null ? inv.getPaymentMethod() : "Không xác định",
                    inv.getStatus() != null ? inv.getStatus() : "Không xác định"
            });
        }

        lblPageInfo.setText("Trang " + currentPage + "/" + totalPages);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }


    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showInvoiceDetail(int invoiceID, List<InvoiceItem> items, Customer customer, BigDecimal discount) {
        InvoiceDetailDialog detailDialog = new InvoiceDetailDialog(this, items, invoiceID, discount, customer);
        detailDialog.setVisible(true);
        tblInvoices.clearSelection();
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
    }
}