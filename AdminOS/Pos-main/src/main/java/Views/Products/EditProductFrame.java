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
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
public class EditProductFrame extends JFrame {
    private UserService userService = UserService.getInstance();
    public int userId = (int) userService.getCurrentUser().getId();

    private ProductFrame productFrame;
    private long idProduct;

    private JTextField nameField, descriptionField, discountField, unitField, sellingPriceField, originalPriceField,
            minQuantityField, barcodeField, quantityField;
    private JComboBox<ComboItem> categoryComboBox, supplierCombobox, statusProductCombobox;
    private JButton removeImageButton, imageButton, editButton;
    private JLabel imageLabel;
    private BufferedImage originalImage;
    private File selectedFile;
    private String imageUrlOld;

    private CategoryController categoryController;
    private SupplierController supplierController;
    private ProductController productController;

    public EditProductFrame(ProductFrame productFrame, long idProduct) {
        this.productFrame = productFrame;
        this.idProduct = idProduct;

        categoryController = new CategoryController();
        supplierController = new SupplierController();
        productController = new ProductController();

        setupUI();
        loadOneProduct();
        setupActions();
    }

    private void setupUI() {
        setTitle("Cập nhật sản phẩm");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Cập nhật sản phẩm", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        add(title, BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new GridBagLayout());
        mainContent.setBackground(Color.decode("#E0E0E0"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 50, 0, 50);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        // tên sản phẩm
        gbc.gridx = 0; gbc.gridy = 0;
        mainContent.add(new JLabel("Tên sản phẩm:"), gbc);
        gbc.gridy++;
        nameField = new JTextField();
        mainContent.add(nameField, gbc);

        // mô tả sản phẩm
        gbc.gridy++;
        mainContent.add(new JLabel("Mô tả:"), gbc);
        gbc.gridy++;
        descriptionField = new JTextField();
        mainContent.add(descriptionField, gbc);

        // danh mục
        gbc.gridy++;
        mainContent.add(new JLabel("Danh mục:"), gbc);
        gbc.gridy++;
        categoryComboBox = new JComboBox<>();
        loadCategoryComboBox();
        mainContent.add(categoryComboBox, gbc);

        // giá gốc
        gbc.gridy++;
        mainContent.add(new JLabel("Giá gốc:"), gbc);
        gbc.gridy++;
        originalPriceField = new JTextField();
        mainContent.add(originalPriceField, gbc);

        // số lượng
        gbc.gridy++;
        mainContent.add(new JLabel("Số lượng:"), gbc);
        gbc.gridy++;
        quantityField = new JTextField();
        mainContent.add(quantityField, gbc);

        // mã vạch/sự kiện
        gbc.gridy++;
        mainContent.add(new JLabel("Mã vạch/Thẻ sự kiện:"), gbc);
        gbc.gridy++;
        barcodeField = new JTextField();
        mainContent.add(barcodeField, gbc);

        // hình ảnh
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridheight = 6; gbc.fill = GridBagConstraints.BOTH;
        JPanel imagePanel = new JPanel(new BorderLayout());
        imageLabel = new JLabel("", JLabel.CENTER);
        imagePanel.add(imageLabel, BorderLayout.CENTER);
        imageButton = new JButton("Chọn ảnh");
        removeImageButton = new JButton("Xoá ảnh");
        JPanel right = new JPanel(new GridLayout(2,1,10,10));
        right.add(imageButton);
        right.add(removeImageButton);
        imagePanel.add(right, BorderLayout.EAST);
        mainContent.add(imagePanel, gbc);

        // nhà cung cấp
        gbc.gridy = 6; gbc.gridx = 1; gbc.gridheight = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainContent.add(new JLabel("Nhà cung cấp:"), gbc);
        gbc.gridy++;
        supplierCombobox = new JComboBox<>();
        loadSuppliersComboBox();
        mainContent.add(supplierCombobox, gbc);

        // giá bán (giá sau giảm giá)
        gbc.gridy++;
        mainContent.add(new JLabel("Giá bán (sau giảm giá):"), gbc);
        gbc.gridy++;
        sellingPriceField = new JTextField();
        mainContent.add(sellingPriceField, gbc);

        // giảm giá
        gbc.gridy++;
        mainContent.add(new JLabel("Giảm giá:"), gbc);
        gbc.gridy++;
        discountField = new JTextField();
        mainContent.add(discountField, gbc);

        // trạng thái
        gbc.gridy++;
        mainContent.add(new JLabel("Trạng thái:"), gbc);
        gbc.gridy++;
        statusProductCombobox = new JComboBox<>();
        statusProductCombobox.addItem(new ComboItem("fale", "Hoạt động"));
        statusProductCombobox.addItem(new ComboItem("true", "Tạm dừng"));
        mainContent.add(statusProductCombobox, gbc);

        add(mainContent, BorderLayout.CENTER);

        editButton = new JButton("Cập nhật");
        editButton.setPreferredSize(new Dimension(0, 50));
        editButton.setBackground(Color.decode("#007BFF"));
        editButton.setForeground(Color.WHITE);
        add(editButton, BorderLayout.SOUTH);
    }

    private void setupActions() {
        imageButton.addActionListener(e -> chooseImage());
        removeImageButton.addActionListener(e -> {
            imageLabel.setIcon(null);
            selectedFile = null;
            originalImage = null;
            imageUrlOld = "";
        });

        editButton.addActionListener(e -> {
            try {
                if (validateInput()) {
                    Product product = new Product();
                    product.setId(idProduct);
                    product.setName(nameField.getText().trim());
                    product.setDescription(descriptionField.getText().trim());
                    product.setPrice(new BigDecimal(originalPriceField.getText().trim()));
                    product.setDiscountPrice(new BigDecimal(discountField.getText().trim()));
                    product.setStock(Integer.parseInt(quantityField.getText().trim()));
                    product.setEventTag(barcodeField.getText().trim());

                    // Xử lý ảnh
                    if (selectedFile != null) {
                        // TODO: Upload ảnh mới và lấy URL
                        // product.setImageUrl(newImageUrl);
                    } else {
                        product.setImageUrl(imageUrlOld);
                    }

                    ComboItem selectedCategory = (ComboItem) categoryComboBox.getSelectedItem();
                    if (selectedCategory != null && !selectedCategory.getValue().isEmpty()) {
                        product.setCategoryId(Long.parseLong(selectedCategory.getValue()));
                    }

                    ComboItem selectedSupplier = (ComboItem) supplierCombobox.getSelectedItem();
                    if (selectedSupplier != null && !selectedSupplier.getValue().isEmpty()) {
                        product.setSupplierId(Long.parseLong(selectedSupplier.getValue()));
                    }

                    ComboItem selectedStatus = (ComboItem) statusProductCombobox.getSelectedItem();
                    product.setDeleted("true".equals(selectedStatus.getValue()));
                    log.info("deleted: {}", product.getDeleted());

                    productController.updateProduct(product.getId(), product);

                    if (productFrame != null) {
                        productFrame.reloadTable();
                    }

                    JOptionPane.showMessageDialog(this, "Cập nhật sản phẩm thành công!");
                    dispose();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
    }

    private boolean validateInput() {
        try {
            // Validate tên sản phẩm
            if (nameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập tên sản phẩm!");
                return false;
            }

            // Validate giá
            new BigDecimal(originalPriceField.getText().trim());
            new BigDecimal(discountField.getText().trim());

            // Validate số lượng
            int stock = Integer.parseInt(quantityField.getText().trim());
            if (stock < 0) {
                JOptionPane.showMessageDialog(this, "Số lượng không được âm!");
                return false;
            }

            // Validate danh mục
            ComboItem selectedCategory = (ComboItem) categoryComboBox.getSelectedItem();
            if (selectedCategory == null || selectedCategory.getValue().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn danh mục!");
                return false;
            }

            // Validate nhà cung cấp
            ComboItem selectedSupplier = (ComboItem) supplierCombobox.getSelectedItem();
            if (selectedSupplier == null || selectedSupplier.getValue().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn nhà cung cấp!");
                return false;
            }

            return true;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số hợp lệ cho giá và số lượng!");
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Dữ liệu nhập vào không hợp lệ!");
            return false;
        }
    }

    private void loadCategoryComboBox() {
        try {
            categoryComboBox.removeAllItems();
            categoryComboBox.addItem(new ComboItem("", "--- Chọn danh mục ---"));

            // TODO: Load danh mục thực tế từ categoryController
            // Ví dụ:
             List<Category> categories = categoryController.getAllCategories();
             for (Category category : categories) {
                 categoryComboBox.addItem(new ComboItem(String.valueOf(category.getId()), category.getName()));
             }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tải danh mục: " + e.getMessage());
        }
    }

    private void loadSuppliersComboBox() {
        try {
            List<Supplier> suppliers = supplierController.findAllSupplier();
            supplierCombobox.removeAllItems();
            supplierCombobox.addItem(new ComboItem("", "--- Nhà cung cấp ---"));
            for (Supplier s : suppliers) {
                supplierCombobox.addItem(new ComboItem(String.valueOf(s.getId()), s.getName()));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tải nhà cung cấp: " + e.getMessage());
        }
    }

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Ảnh", "jpg", "png", "jpeg"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            try {
                originalImage = ImageIO.read(selectedFile);
                Image scaled = originalImage.getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaled));
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Không thể đọc ảnh!");
            }
        }
    }

    private void loadOneProduct() {
        try {
            Product product = productController.findOneProduct(idProduct);

            nameField.setText(product.getName());
            descriptionField.setText(product.getDescription() != null ? product.getDescription() : "");
            originalPriceField.setText(product.getPrice() != null ? product.getPrice().toString() : "0");
            discountField.setText(product.getDiscountPrice() != null ? product.getDiscountPrice().toString() : "0");
            quantityField.setText(product.getStock() != null ? String.valueOf(product.getStock()) : "0");
            barcodeField.setText(product.getEventTag() != null ? product.getEventTag() : "");

            // Set danh mục
            if (product.getCategoryId() != null) {
                setComboBoxSelection(categoryComboBox, String.valueOf(product.getCategoryId()));
            }

            // Set nhà cung cấp
            if (product.getSupplierId() != null) {
                setComboBoxSelection(supplierCombobox, String.valueOf(product.getSupplierId()));
            }

            // Set trạng thái
            statusProductCombobox.setSelectedItem(
                    Boolean.TRUE.equals(product.getDeleted()) ?
                            new ComboItem("true", "Tạm dừng") :
                            new ComboItem("false", "Hoạt động")
            );

            // Load ảnh
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                try {
                    URL url = new URL(product.getImageUrl());
                    BufferedImage img = ImageIO.read(url);
                    if (img != null) {
                        Image scaled = img.getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                        imageLabel.setIcon(new ImageIcon(scaled));
                        imageUrlOld = product.getImageUrl();
                    }
                } catch (IOException e) {
                    imageLabel.setText("Không tải được ảnh");
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi khi tải thông tin sản phẩm: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void setComboBoxSelection(JComboBox<ComboItem> comboBox, String value) {
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            ComboItem item = comboBox.getItemAt(i);
            if (item.getValue().equals(value)) {
                comboBox.setSelectedIndex(i);
                break;
            }
        }
    }
}