package Utils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class PaginationPanel extends JPanel {
    private JLabel pageLabel;
    private JButton prevButton, nextButton;

    public PaginationPanel(ActionListener listener) {
        setLayout(new FlowLayout(FlowLayout.CENTER));
        prevButton = new JButton("← Trước");
        nextButton = new JButton("Sau →");
        pageLabel = new JLabel("Trang 1 / 1");

        prevButton.setActionCommand("prev");
        nextButton.setActionCommand("next");
        prevButton.addActionListener(listener);
        nextButton.addActionListener(listener);

        add(prevButton);
        add(pageLabel);
        add(nextButton);
    }

    public void update(int currentPage, int totalPages) {
        if (totalPages < 1) totalPages = 1;
        pageLabel.setText(currentPage + " / " + totalPages);
        prevButton.setEnabled(currentPage > 1);
        nextButton.setEnabled(currentPage < totalPages);
    }

}
