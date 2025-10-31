package com.example.Service;

import com.example.DTO.Review;
import com.example.Utils.ApiResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Service
public class ReviewService {

    private final RestTemplate restTemplate;
    private static final String REVIEWS_API_URL = "/api/reviews";
    private static final String BASE_URL = "http://localhost:8080";

    public ReviewService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<Review> getReviewsByProductId(Long productId) {
        String url = BASE_URL + REVIEWS_API_URL + "/product/" + productId;

        ResponseEntity<ApiResponse<List<Review>, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<List<Review>, Object>>() {}
        );

        ApiResponse<List<Review>, Object> apiResponse = response.getBody();
        return apiResponse != null ? apiResponse.getData() : Collections.emptyList();
    }

    public Review createReview(Review review) {
        // TODO: Implement create review
        return null;
    }

    public Review updateReview(Long id, Review review) {
        // TODO: Implement update review
        return null;
    }

    public void deleteReview(Long id) {
        // TODO: Implement delete review
    }
}
