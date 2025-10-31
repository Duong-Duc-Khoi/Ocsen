package Views;

import Services.AuthService;
import Services.UserService;
import Utils.FrameManager;
import Utils.UpdateDiscount;
import Views.Auth.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.net.URL;

public class HomeFrame extends JFrame {
    private JSplitPane splitPane;
    private static AuthService authService;
    private static UserService userService;

    public HomeFrame() {
        setTitle("POS - Trang Chủ: Chào mừng " + userService.getInstance().getCurrentUser().getName());
        setSize(1200, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        UpdateDiscount productService = new UpdateDiscount();
        productService.scheduleAutoUpdateDiscount();
    }

    private void initComponents() {
        JLabel titleLabel = new JLabel("CỬA HÀNG TIỆN LỢI POSGG", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 34));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(new Color(75, 165, 165));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JPanel imagePanel = createImagePanel();
        Font buttonFont = new Font("Segoe UI", Font.PLAIN, 16);

        JPanel buttonPanel = new JPanel(new GridLayout(9, 1, 12, 12));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        buttonPanel.setBackground(Color.WHITE);

        JButton btnSale = createStyledButton("Bán hàng", buttonFont);
        JButton btnProduct = createStyledButton("Quản lý sản phẩm", buttonFont);
        JButton btnSupplier = createStyledButton("Quản lý nhà cung cấp", buttonFont);
        JButton btnCategory = createStyledButton("Quản lý danh mục", buttonFont);
        JButton btnAccount = createStyledButton("Quản lý tài khoản", buttonFont);
        JButton btnCustomer = createStyledButton("Khách hàng thân thiết", buttonFont);
        JButton btnStatiscal = createStyledButton("Thống kê, báo cáo", buttonFont);
        JButton btnLogout = createStyledButton("Đăng xuất", buttonFont);

        buttonPanel.add(btnSale);

        buttonPanel.add(btnProduct);
        buttonPanel.add(btnSupplier);
        buttonPanel.add(btnCategory);
        buttonPanel.add(btnAccount);
        buttonPanel.add(btnCustomer);
        buttonPanel.add(btnStatiscal);

        buttonPanel.add(btnLogout);

        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, imagePanel, buttonPanel);
        splitPane.setDividerLocation(3 * getWidth() / 5);
        splitPane.setDividerSize(0);

        setLayout(new BorderLayout());
        add(titleLabel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                splitPane.setDividerLocation(3 * getWidth() / 5);
            }
        });

        btnProduct.addActionListener(e -> FrameManager.showProductsFrame());
        btnSale.addActionListener(e -> FrameManager.showSaleFrame());
        btnAccount.addActionListener(e -> FrameManager.showAccountFrame());
        btnCustomer.addActionListener(e -> FrameManager.showCusomerFrame());
        btnStatiscal.addActionListener(e -> FrameManager.showStatisticsFrame());
        btnCategory.addActionListener(e -> FrameManager.showCategoryFrame());
        btnSupplier.addActionListener(e -> FrameManager.showSupplierFrame());
        btnLogout.addActionListener(e -> logout());
    }

    private JButton createStyledButton(String text, Font font) {
        JButton button = new JButton(text);
        button.setFont(font);
        button.setBackground(new Color(0, 153, 153));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return button;
    }

    private JPanel createImagePanel() {
        return new JPanel(new BorderLayout()) {
            private ImageIcon gifIcon;

            {
                try {
                    URL imageUrl = new URL("https://i.pinimg.com/originals/37/7d/fb/377dfb824264c01e9d3030556e249306.gif");
                    gifIcon = new ImageIcon(imageUrl);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (gifIcon != null) {
                    Image image = gifIcon.getImage();
                    g.drawImage(image, 0, 0, getWidth() - 10, getHeight() - 10, this);
                }
            }
        };
    }

    private void logout() {
        dispose();
        FrameManager.closeAll();
        JOptionPane.showMessageDialog(this, "Bạn đã đăng xuất!");
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
