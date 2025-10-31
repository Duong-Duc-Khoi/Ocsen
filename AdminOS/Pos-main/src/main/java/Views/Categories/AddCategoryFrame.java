package Views.Categories;

import Controllers.CategoryController;
import DTO.Category;
import Services.UserService;
import Utils.ComboItem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

public class AddCategoryFrame extends JFrame {
    private JComboBox<ComboItem> statusCategoryCombobox;
    private int pd = 20;
    private final CategoryController categoryController = new CategoryController();
    private final UserService userService = UserService.getInstance();
    private final int userId = (int) userService.getCurrentUser().getId();
    private final CategoryFrame categoryFrame;
    private JButton addButton;
    private JTextField nameField;
    private JTextArea descriptionField;

    public AddCategoryFrame(CategoryFrame categoryFrame) {
        this.categoryFrame = categoryFrame;
        initUI();
        addListeners();
    }

    private void initUI() {
        setTitle("Tạo danh mục");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Tạo danh mục", JLabel.CENTER);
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
        gbc.gridy = 2;
        gbc.ipady = 0;
        JLabel statusLabel = new JLabel("Trạng thái:");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        mainContent.add(statusLabel, gbc);

        gbc.gridy = 3;
        gbc.ipady = pd;
        statusCategoryCombobox = new JComboBox<>();
        statusCategoryCombobox.addItem(new ComboItem("", "--- Trạng thái ---"));
        statusCategoryCombobox.addItem(new ComboItem("true", "Hoạt động"));
        statusCategoryCombobox.addItem(new ComboItem("false", "Tạm dừng"));
        statusCategoryCombobox.setFont(new Font("Arial", Font.PLAIN, 15));
        mainContent.add(statusCategoryCombobox, gbc);

        // --- Mô tả ---
        gbc.gridy = 4;
        gbc.ipady = 0;
        JLabel descriptionLabel = new JLabel("Mô tả:");
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        mainContent.add(descriptionLabel, gbc);

        gbc.gridy = 5;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        descriptionField = new JTextArea();
        descriptionField.setFont(new Font("Arial", Font.PLAIN, 16));
        JScrollPane scrollPane = new JScrollPane(descriptionField);
        mainContent.add(scrollPane, gbc);

        add(mainContent, BorderLayout.CENTER);

        // --- Nút thêm ---
        addButton = new JButton("+ Tạo mới");
        addButton.setPreferredSize(new Dimension(0, 50));
        addButton.setBackground(Color.decode("#007BFF"));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Arial", Font.PLAIN, 18));
        add(addButton, BorderLayout.SOUTH);
    }

    private void addListeners() {
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String nameCategory = nameField.getText().trim();
                    String descriptionCategory = descriptionField.getText().trim();
                    ComboItem selectedStatus = (ComboItem) statusCategoryCombobox.getSelectedItem();

                    if (nameCategory.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Vui lòng nhập tên danh mục!");
                        return;
                    }

                    if (selectedStatus == null || selectedStatus.getValue().isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Vui lòng chọn trạng thái!");
                        return;
                    }

                    boolean status = Boolean.parseBoolean(selectedStatus.getValue());

                    categoryController.createNewCategory(
                            nameCategory,
                            descriptionCategory,
                            status
                    );

                    if (categoryFrame != null) {
                        categoryFrame.reloadTable();
                    }

                    JOptionPane.showMessageDialog(null, "Tạo danh mục thành công!");
                    dispose();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });
    }
}
