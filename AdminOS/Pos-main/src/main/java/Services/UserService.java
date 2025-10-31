package Services;

import DTO.User;
import Utils.ApiHelper;
import Utils.DBConnection;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@RequiredArgsConstructor
public class UserService {
    public static UserService instance;
    private final AuthService authService = AuthService.getInstance();
    private User currentUser;
    private static final String BASE_URL = "http://localhost:8080/api/user/username";

    public static UserService getInstance() {
        if (instance == null) {
            instance = new UserService();
        }
        return instance;
    }

    public User fetchCurrentUser() {
        try {
            String token = authService.getJwtToken();
            if (token == null || token.isEmpty()) {
                System.err.println("JWT token is null or empty");
                return null;
            }

            String[] parts = token.split("\\.");
            if (parts.length < 2) {
                System.err.println("Invalid JWT token format");
                return null;
            }

            String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]));
            JSONObject payload = new JSONObject(payloadJson);
            String username = payload.optString("sub", null);
            if (username == null) {
                System.err.println("Cannot extract username from token");
                return null;
            }

            User user = ApiHelper.get(BASE_URL + "/" + username, User.class, token);

            this.currentUser = user;
            return user;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Trả về user hiện tại (cache)
     */
    public User getCurrentUser() {
        if (currentUser == null) {
            currentUser = fetchCurrentUser();
        }
        return currentUser;
    }

    /**
     * Xóa user hiện tại (khi logout)
     */
    public void clearCurrentUser() {
        this.currentUser = null;
    }


}
