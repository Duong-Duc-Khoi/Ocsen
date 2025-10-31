package Views.Categories;

import Controllers.CategoryController;
import DTO.Category;
import DTO.Session;
import Services.UserService;
import Utils.ComboItem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

public class EditCategoryFrame extends JFrame {
    private JComboBox<ComboItem> statusCategoryCombobox;
    private int pd = 20;
    private final CategoryController categoryController = new CategoryController();
    private final UserService userService = UserService.getInstance();
    private final int userId = (int) userService.getCurrentUser().getId();
    private final CategoryFrame categoryFrame;
    private JButton editButton;
    private JTextField nameField;
    private JTextArea descriptionField;
    private final long idCategoryGlobal;

    private void initComponents() {
        setTitle("Sửa danh mục");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Sửa danh mục", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        add(title, BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new GridBagLayout());
        mainContent.setBackground(Color.decode("#E0E0E0"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 50, 0, 50);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // --- Tên danh mục ---
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel nameLabel = new JLabel("Tên danh mục:");
        nameLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        mainContent.add(nameLabel, gbc);

        gbc.gridy = 1;
        gbc.ipady = pd;
        nameField = new JTextField();
        nameField.setFont(new Font("Arial", Font.PLAIN, 15));
        mainContent.add(nameField, gbc);

        // --- Trạng thái ---
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.ipady = 0;
        JLabel statusLabel = new JLabel("Trạng thái:");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        mainContent.add(statusLabel, gbc);

        gbc.gridy = 3;
        gbc.ipady = pd;
        statusCategoryCombobox = new JComboBox<>();
        statusCategoryCombobox.addItem(new ComboItem("", "--- Trạng thái ---"));
        statusCategoryCombobox.addItem(new ComboItem("active", "Hoạt động"));
        statusCategoryCombobox.addItem(new ComboItem("inactive", "Tạm dừng"));
        statusCategoryCombobox.setFont(new Font("Arial", Font.PLAIN, 15));
        mainContent.add(statusCategoryCombobox, gbc);

        // --- Mô tả ---
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.ipady = 0;
        JLabel descriptionCategoryLabel = new JLabel("Mô tả:");
        descriptionCategoryLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        mainContent.add(descriptionCategoryLabel, gbc);

        gbc.gridy = 5;
        gbc.ipady = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        descriptionField = new JTextArea();
        descriptionField.setFont(new Font("Arial", Font.PLAIN, 18));
        JScrollPane scrollPane = new JScrollPane(descriptionField);
        mainContent.add(scrollPane, gbc);

        add(mainContent, BorderLayout.CENTER);

        // --- Nút cập nhật ---
        editButton = new JButton("Cập nhật");
        editButton.setPreferredSize(new Dimension(0, 50));
        editButton.setBackground(Color.decode("#007BFF"));
        editButton.setForeground(Color.WHITE);
        editButton.setFont(new Font("Arial", Font.PLAIN, 18));
        add(editButton, BorderLayout.SOUTH);
    }

    public EditCategoryFrame(CategoryFrame categoryFrame, long idCategory) {
        this.categoryFrame = categoryFrame;
        this.idCategoryGlobal = idCategory;

        Category category = getCategory(idCategory);
        initComponents();

        // Gán giá trị ban đầu
        nameField.setText(category.getName() != null ? category.getName().trim() : "");

        boolean status = category.isStatus();

        String label = status ? "Hoạt động" : "Tạm dừng";
        String value = status ? "true" : "false";

        statusCategoryCombobox.setSelectedItem(new ComboItem(value, label));

        descriptionField.setText(category.getDescription() != null ? category.getDescription().trim() : "");

        // Sự kiện cập nhật
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String nameCategory = nameField.getText().trim();
                    ComboItem statusCategoryComboItem = (ComboItem) statusCategoryCombobox.getSelectedItem();
                    String statusCategory = statusCategoryComboItem.getValue();
                    String descriptionCategory = descriptionField.getText().trim();

                    if (nameCategory.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Chưa nhập tên danh mục!");
                        return;
                    }
                    if (statusCategory.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Chưa chọn trạng thái danh mục!");
                        return;
                    }
                    boolean sts = Boolean.parseBoolean(((ComboItem) statusCategoryCombobox.getSelectedItem()).getValue());
                    categoryController.updateCategory(idCategoryGlobal, nameCategory, descriptionCategory, sts);
                    JOptionPane.showMessageDialog(null, "Sửa danh mục thành công!");
                    if (categoryFrame != null) {
                        categoryFrame.reloadTable();
                    }
                    dispose();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });
    }

    public Category getCategory(long idCategory) {
        return categoryController.getCategory(idCategory);
    }
}
