package com.example.Service;

import com.example.DTO.CartItem;
import com.example.Utils.ApiResponse;
import com.example.Utils.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartApiService {

    private static final String API_URL = "http://localhost:8080/api/cart-items";
    private final RestTemplate restTemplate = new RestTemplate();

    // ---------------- LẤY GIỎ HÀNG ----------------
    @SuppressWarnings("unchecked")
    public List<CartItem> getCartItems(HttpServletRequest request, HttpSession session) {
        String token = getTokenFromCookies(request);

        if (token != null && !token.isEmpty()) { // 🔐 Đã đăng nhập → gọi API
            try {
                Long userId = JwtUtil.getId(token);

                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(token);
                HttpEntity<Void> entity = new HttpEntity<>(headers);

                ResponseEntity<ApiResponse<List<CartItem>, Object>> response = restTemplate.exchange(
                        API_URL + "/user/" + userId,
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<ApiResponse<List<CartItem>, Object>>() {}
                );

                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null && response.getBody().getData() != null) {
                    return response.getBody().getData();
                }
            } catch (Exception e) {
                System.err.println("⚠️ Lỗi lấy giỏ hàng từ API: " + e.getMessage());
            }
        }

        // 🧑‍💻 Nếu chưa đăng nhập → dùng session
        List<CartItem> cart = (List<CartItem>) session.getAttribute("CART");
        if (cart == null) cart = new ArrayList<>();
        return cart;
    }

    // ---------------- TÍNH TỔNG ----------------
    public double getTotal(List<CartItem> cartItems) {
        return cartItems.stream().mapToDouble(CartItem::getTotal).sum();
    }

    // ---------------- THÊM SẢN PHẨM ----------------
    public void addToCart(HttpServletRequest request, HttpSession session, CartItem item) {
        String token = getTokenFromCookies(request);

        if (token != null && !token.isEmpty()) {
            try {
                Long userId = JwtUtil.getId(token);
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(token);
                headers.setContentType(MediaType.APPLICATION_JSON);

                HttpEntity<CartItem> entity = new HttpEntity<>(item, headers);
                restTemplate.exchange(
                        API_URL + "/add?userId=" + userId,
                        HttpMethod.POST,
                        entity,
                        String.class
                );
                return;
            } catch (Exception e) {
                System.err.println("⚠️ Lỗi thêm giỏ hàng DB: " + e.getMessage());
            }
        }

        // Session fallback
        List<CartItem> cart = getCartItems(request, session);
        boolean exists = false;
        for (CartItem c : cart) {
            if (c.getProductId().equals(item.getProductId())) {
                c.setQuantity(c.getQuantity() + item.getQuantity());
                exists = true;
                break;
            }
        }
        if (!exists) cart.add(item);
        session.setAttribute("CART", cart);
    }

    // ---------------- CẬP NHẬT SỐ LƯỢNG ----------------
    public void updateQuantity(HttpServletRequest request, HttpSession session, Long productId, int newQuantity) {
        String token = getTokenFromCookies(request);

        if (token != null && !token.isEmpty()) {
            try {
                Long userId = JwtUtil.getId(token);
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(token);

                Map<String, Object> body = Map.of(
                        "userId", userId,
                        "productId", productId,
                        "quantity", newQuantity
                );

                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
                restTemplate.exchange(
                        API_URL + "/update",
                        HttpMethod.PUT,
                        entity,
                        String.class
                );
                return;
            } catch (Exception e) {
                System.err.println("⚠️ Lỗi cập nhật số lượng DB: " + e.getMessage());
            }
        }

        // Session fallback
        List<CartItem> cart = getCartItems(request, session);
        for (CartItem item : cart) {
            if (item.getProductId().equals(productId)) {
                item.setQuantity(newQuantity);
                break;
            }
        }
        session.setAttribute("CART", cart);
    }

    // ---------------- XÓA 1 SẢN PHẨM ----------------
    public void removeItem(HttpServletRequest request, HttpSession session, Long productId) {
        String token = getTokenFromCookies(request);

        if (token != null && !token.isEmpty()) {
            try {
                Long userId = JwtUtil.getId(token);
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(token);

                restTemplate.exchange(
                        API_URL + "/remove?userId=" + userId + "&productId=" + productId,
                        HttpMethod.DELETE,
                        new HttpEntity<>(headers),
                        String.class
                );
                return;
            } catch (Exception e) {
                System.err.println("⚠️ Lỗi xóa sản phẩm DB: " + e.getMessage());
            }
        }

        // Session fallback
        List<CartItem> cart = getCartItems(request, session);
        cart.removeIf(i -> i.getProductId().equals(productId));
        session.setAttribute("CART", cart);
    }

    // ---------------- XÓA TẤT CẢ ----------------
    public void clear(HttpServletRequest request, HttpSession session) {
        String token = getTokenFromCookies(request);

        if (token != null && !token.isEmpty()) {
            try {
                Long userId = JwtUtil.getId(token);
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(token);

                restTemplate.exchange(
                        API_URL + "/clear?userId=" + userId,
                        HttpMethod.DELETE,
                        new HttpEntity<>(headers),
                        String.class
                );
                return;
            } catch (Exception e) {
                System.err.println("⚠️ Lỗi clear giỏ hàng DB: " + e.getMessage());
            }
        }

        session.removeAttribute("CART");
    }

    // ---------------- LẤY TOKEN TỪ COOKIE ----------------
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