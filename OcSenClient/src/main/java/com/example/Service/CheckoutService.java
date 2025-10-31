package com.example.Service;

import com.example.Utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class CheckoutService {
    private final RestTemplate restTemplate;

    private static final String API_URL = "http://localhost:8080/api/checkout";
    public CheckoutService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    public boolean checkout(HttpServletRequest request) {
        try {
            String token = getTokenFromCookies(request);
            if (token == null || token.isEmpty()) {
                log.warn("⚠️ Không tìm thấy JWT trong cookie");
                return false;
            }

            Long userId = JwtUtil.getId(token);
            if (userId == null) {
                log.warn("⚠️ Token không hợp lệ, không lấy được userId");
                return false;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            restTemplate.exchange(
                    API_URL + "/" + userId,
                    HttpMethod.POST,
                    entity,
                    Void.class
            );

            log.info("✅ Checkout thành công cho userId: {}", userId);
            return true;

        } catch (Exception e) {
            log.error("❌ Checkout thất bại: {}", e.getMessage());
            return false;
        }
    }

    private String getTokenFromCookies(HttpServletRequest request) {
        if (request.getCookies() == null) return null;
        for (var cookie : request.getCookies()) {
            if ("JWT_TOKEN".equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
