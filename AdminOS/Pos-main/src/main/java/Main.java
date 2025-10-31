import Utils.FrameManager;
import Utils.UpdateDiscount;
import Views.Auth.RegisterFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        String[] options = {"Login", "Register"};
        int choice = JOptionPane.showOptionDialog(null, "Select an option", "Welcome",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        if (choice == 1) {
            FrameManager.showRegisterFrame();
        } else {
            FrameManager.showLoginFrame();
        }
    }
}