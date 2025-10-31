package com.example.Service;

import com.example.DTO.User;
import com.example.Enums.Role;
import com.example.Utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;

@Service

public class UserService {
    private static final String API_BASE_URL = "http://localhost:8080/api/user";
    private final RestTemplate restTemplate;

    public UserService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public User findByUsername(String username, String token) {
        try {
            String url = API_BASE_URL + "/username/" + username;

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + token);

            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<ApiResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    ApiResponse.class
            );

            // Dữ liệu thực nằm trong `data`
            LinkedHashMap data = (LinkedHashMap) response.getBody().getData();
            if (data == null) return null;

            User user = new User();
            user.setId(((Number) data.get("id")).longValue());
            user.setUsername((String) data.get("username"));
            user.setEmail((String) data.get("email"));
            user.setName((String) data.get("name"));
            user.setPhone((String) data.get("phone"));
            user.setAddress((String) data.get("address"));
            user.setRole(Role.valueOf((String) data.get("role")));

            return user;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

