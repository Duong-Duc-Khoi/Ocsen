package Views.Products;

import Controllers.CategoryController;
import Controllers.ProductController;
import Controllers.SupplierController;
import DTO.Category;
import DTO.Product;
import DTO.Supplier;
import Services.UserService;
import Utils.ComboItem;
import com.toedter.calendar.JDateChooser;
import com.toedter.calendar.JTextFieldDateEditor;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AddProductFrame extends JFrame {
    private final UserService userService = UserService.getInstance();
    private final int userId = (int) userService.getCurrentUser().getId();
    private final ProductFrame productFrame;
    private final CategoryController categoryController;
    private final SupplierController supplierController;
    private final ProductController productController;

    private JTextField nameField, discountField, unitField, sellingPriceField, originalPriceField,
            minQuantityField, barcodeField, quantityField;
    private JComboBox<ComboItem> categoryComboBox, supplierCombobox, statusProductCombobox;
    private JButton removeImageButton, imageButton, addButton;
    private JLabel imageLabel;
    private BufferedImage originalImage;
    private File selectedFile;
    private JDateChooser useByDateField;

    private final int pd = 20;

    public AddProductFrame(ProductFrame productFrame) {
        this.productFrame = productFrame;
        this.categoryController = new CategoryController();
        this.supplierController = new SupplierController();
        this.productController = new ProductController();

        initUI();
        loadCategoryComboBox();
        loadSuppliersComboBox();
        initEvents();
    }

    private void initUI() {
        setTitle("Thêm sản phẩm");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Tạo sản phẩm", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        add(title, BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new GridBagLayout());
        mainContent.setBackground(Color.decode("#F5F5F5"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 50, 0, 50);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        // ===== Cột trái =====
        gbc.gridx = 0;
        gbc.gridy = 0;
        addLabel(mainContent, gbc, "Tên sản phẩm:");
        nameField = addTextField(mainContent, gbc);

        addLabel(mainContent, gbc, "Danh mục:");
        categoryComboBox = new JComboBox<>();
        categoryComboBox.setFont(new Font("Arial", Font.PLAIN, 15));
        mainContent.add(categoryComboBox, nextRow(gbc));

        addLabel(mainContent, gbc, "Giá gốc:");
        originalPriceField = addTextField(mainContent, gbc);

        addLabel(mainContent, gbc, "Số lượng:");
        quantityField = addTextField(mainContent, gbc);

        addLabel(mainContent, gbc, "Mã vạch:");
        barcodeField = addTextField(mainContent, gbc);

        addLabel(mainContent, gbc, "Số lượng tối thiểu:");
        minQuantityField = addTextField(mainContent, gbc);

        addLabel(mainContent, gbc, "Trạng thái:");
        statusProductCombobox = new JComboBox<>();
        statusProductCombobox.addItem(new ComboItem("active", "Hoạt động"));
        statusProductCombobox.addItem(new ComboItem("inactive", "Tạm dừng"));
        mainContent.add(statusProductCombobox, nextRow(gbc));

        // ===== Cột phải =====
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridheight = 4;
        gbc.fill = GridBagConstraints.BOTH;

        // Ảnh sản phẩm
        JPanel imagePanel = new JPanel(new BorderLayout());
        imageLabel = new JLabel("Chưa có ảnh", JLabel.CENTER);
        imageLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        imagePanel.add(imageLabel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        imageButton = new JButton("Chọn ảnh");
        removeImageButton = new JButton("Xóa ảnh");
        buttonPanel.add(imageButton);
        buttonPanel.add(removeImageButton);
        imagePanel.add(buttonPanel, BorderLayout.SOUTH);
        mainContent.add(imagePanel, gbc);

        gbc.gridheight = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addLabel(mainContent, gbc, "Nhà cung cấp:");
        supplierCombobox = new JComboBox<>();
        supplierCombobox.setFont(new Font("Arial", Font.PLAIN, 15));
        mainContent.add(supplierCombobox, nextRow(gbc));

        addLabel(mainContent, gbc, "Giá bán:");
        sellingPriceField = addTextField(mainContent, gbc);

        addLabel(mainContent, gbc, "Đơn vị:");
        unitField = addTextField(mainContent, gbc);

        addLabel(mainContent, gbc, "Hạn sử dụng:");
        useByDateField = new JDateChooser();
        useByDateField.setDateFormatString("dd/MM/yyyy");
        ((JTextFieldDateEditor) useByDateField.getDateEditor()).setEditable(false);
        mainContent.add(useByDateField, nextRow(gbc));

        addLabel(mainContent, gbc, "Giảm giá (%):");
        discountField = addTextField(mainContent, gbc);

        add(mainContent, BorderLayout.CENTER);

        addButton = new JButton("+ Tạo mới");
        addButton.setBackground(Color.decode("#007BFF"));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Arial", Font.BOLD, 18));
        add(addButton, BorderLayout.SOUTH);
    }

    private void initEvents() {
        imageButton.addActionListener(e -> chooseImage());
        removeImageButton.addActionListener(e -> clearImage());
        imageLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (originalImage != null) showFullImage(originalImage);
            }
        });

        // Validate chỉ nhập số
        addNumericValidation(originalPriceField);
        addNumericValidation(sellingPriceField);
        addNumericValidation(quantityField);
        addNumericValidation(minQuantityField);
        addNumericValidation(discountField);

        addButton.addActionListener(e -> handleAddProduct());
    }

    private void handleAddProduct() {
        try {
            String name = nameField.getText().trim();
            String categoryId = ((ComboItem) categoryComboBox.getSelectedItem()).getValue();
            String supplierId = ((ComboItem) supplierCombobox.getSelectedItem()).getValue();
            String status = ((ComboItem) statusProductCombobox.getSelectedItem()).getValue();
            boolean deleted = "inactive".equalsIgnoreCase(status); // "Hoạt động" -> false, "Tạm dừng" -> true


            if (name.isEmpty()) throw new IllegalArgumentException("Vui lòng nhập tên sản phẩm!");
            if (categoryId.isEmpty()) throw new IllegalArgumentException("Vui lòng chọn danh mục!");
            if (supplierId.isEmpty()) throw new IllegalArgumentException("Vui lòng chọn nhà cung cấp!");

            String originalPrice = originalPriceField.getText();
            String sellingPrice = sellingPriceField.getText();
            String quantity = quantityField.getText();
            String unit = unitField.getText();
            String discount = discountField.getText();
            String barcode = barcodeField.getText();
            String minQuantity = minQuantityField.getText();

            Date useByDate = useByDateField.getDate();
            String useByDateStr = null;
            if (useByDate != null)
                useByDateStr = new SimpleDateFormat("yyyy-MM-dd 00:00:00").format(useByDate);

            Product product = new Product();
            product.setName(name);
            product.setDeleted(deleted);
            product.setCategoryId(Long.parseLong(categoryId));
            product.setSupplierId(Long.parseLong(supplierId));

            productController.createProduct(product);

            JOptionPane.showMessageDialog(this, "Thêm sản phẩm thành công!");
            if (productFrame != null) productFrame.reloadTable();
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCategoryComboBox() {
        try {
            categoryComboBox.removeAllItems();
            categoryComboBox.addItem(new ComboItem("", "--- Chọn danh mục ---"));
            List<Category> categories = categoryController.getAllCategories();
            for (Category c : categories) {
                categoryComboBox.addItem(new ComboItem(String.valueOf(c.getId()), c.getName()));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Không thể tải danh mục!");
        }
    }

    private void loadSuppliersComboBox() {
        try {
            supplierCombobox.removeAllItems();
            supplierCombobox.addItem(new ComboItem("", "--- Nhà cung cấp ---"));
            ArrayList<Supplier> suppliers = supplierController.getSupplierActive();
            for (Supplier s : suppliers) {
                supplierCombobox.addItem(new ComboItem(String.valueOf(s.getId()), s.getName()));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Không thể tải nhà cung cấp!");
        }
    }

    private void chooseImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Images", "jpg", "png", "jpeg"));
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            try {
                originalImage = ImageIO.read(selectedFile);
                Image scaled = getScaledImage(originalImage, 150, 150);
                imageLabel.setIcon(new ImageIcon(scaled));
                imageLabel.setText("");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Không thể đọc ảnh!");
            }
        }
    }

    private void clearImage() {
        selectedFile = null;
        originalImage = null;
        imageLabel.setIcon(null);
        imageLabel.setText("Chưa có ảnh");
    }

    private void showFullImage(BufferedImage img) {
        Image scaled = getScaledImage(img, 800, 600);
        JLabel label = new JLabel(new ImageIcon(scaled), JLabel.CENTER);
        JDialog dialog = new JDialog(this, "Xem ảnh", true);
        dialog.add(new JScrollPane(label));
        dialog.setSize(900, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private Image getScaledImage(BufferedImage srcImg, int maxWidth, int maxHeight) {
        int width = srcImg.getWidth();
        int height = srcImg.getHeight();
        double scale = Math.min((double) maxWidth / width, (double) maxHeight / height);
        return srcImg.getScaledInstance((int) (width * scale), (int) (height * scale), Image.SCALE_SMOOTH);
    }

    // Helpers
    private void addLabel(JPanel panel, GridBagConstraints gbc, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 18));
        panel.add(label, gbc);
        gbc.gridy++;
    }

    private JTextField addTextField(JPanel panel, GridBagConstraints gbc) {
        gbc.gridy++;
        gbc.ipady = pd;
        JTextField field = new JTextField();
        field.setFont(new Font("Arial", Font.PLAIN, 15));
        panel.add(field, gbc);
        gbc.gridy++;
        return field;
    }

    private GridBagConstraints nextRow(GridBagConstraints gbc) {
        gbc.gridy++;
        gbc.ipady = pd;
        return gbc;
    }

    private void addNumericValidation(JTextField field) {
        field.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != '.') e.consume();
                if (c == '.' && field.getText().contains(".")) e.consume();
            }
        });
    }
}
