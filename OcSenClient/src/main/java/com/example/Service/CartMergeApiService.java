package com.example.Service;


import com.example.DTO.CartItem;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class CartMergeApiService {
    private static final String API_URL = "http://localhost:8080/api/cart-items/actions/merge";
    private final RestTemplate restTemplate = new RestTemplate();

    public boolean mergeCart(Long userId, List<CartItem> cartItems) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<List<CartItem>> entity = new HttpEntity<>(cartItems, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    API_URL + "?userId=" + userId,
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<String>() {}
            );

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            System.err.println("❌ Lỗi gọi API mergeCart: " + e.getMessage());
            return false;
        }
    }
}
