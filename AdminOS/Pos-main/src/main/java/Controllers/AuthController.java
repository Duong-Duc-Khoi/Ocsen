package Controllers;


import DTO.LoginRequest;
import Services.AuthService;
import Views.Auth.LoginFrame;
import Views.HomeFrame;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;

@Slf4j
public class AuthController {
    private LoginFrame view;
    private AuthService authService = AuthService.getInstance();

    public AuthController(LoginFrame view) {
        this.view = view;
        this.authService = authService;
    }

    public void login(LoginRequest request) throws Exception {
        new Thread(() -> {
            try {
                boolean success = authService.login(request);
                log.info("Login Token: {}", authService.getJwtToken());
                if (success) {
                    view.dispose();
                    HomeFrame homeFrame = new HomeFrame();
                    homeFrame.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(view, "Login failed!");
                    view.refresh();
                }
            } catch (Exception e) {
                e.getMessage();
            }
        }).start();
    }

    public String getJwtToken() {
        return authService.getJwtToken();
    }
}
