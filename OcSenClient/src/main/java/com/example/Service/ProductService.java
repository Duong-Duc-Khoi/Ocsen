package com.example.Service;

import com.example.DTO.PageMeta;
import com.example.DTO.Product;
import com.example.DTO.ProductFilter;
import com.example.Utils.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class ProductService {

    private final RestTemplate restTemplate;
    private static final String PRODUCTS_API_URL = "/api/products";
    private static final String BASE_URL = "http://localhost:8080";

    public ProductService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public ApiResponse<List<Product>, PageMeta> filterProducts(ProductFilter filter, int page, int size) {
        String url = "http://localhost:8080/api/products/filter";

        // Build URL with query parameters
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url)
                .queryParam("page", page)
                .queryParam("size", size);

        // Add filter parameters if they exist
        if (filter != null) {
            if (filter.getName() != null && !filter.getName().isEmpty()) {
                builder.queryParam("name", filter.getName());
            }
            if (filter.getMinPrice() != null) {
                builder.queryParam("minPrice", filter.getMinPrice());
            }
            if (filter.getMaxPrice() != null) {
                builder.queryParam("maxPrice", filter.getMaxPrice());
            }
            if (filter.getCategoryId() != null) {
                builder.queryParam("categoryId", filter.getCategoryId());
            }
            if (filter.getSupplierId() != null) {
                builder.queryParam("supplierId", filter.getSupplierId());
            }
            if (filter.getEventTag() != null && !filter.getEventTag().isEmpty()) {
                builder.queryParam("eventTag", filter.getEventTag());
            }
        }

        try {
            ResponseEntity<ApiResponse<List<Product>, PageMeta>> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<List<Product>, PageMeta>>() {}
            );

            return response.getBody();
        } catch (Exception e) {
            System.err.println("ERROR calling filterProducts API: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // Lấy chi tiết sản phẩm theo ID
    public Product getProductById(Long id) {
        String url = BASE_URL + PRODUCTS_API_URL + "/" + id;

        ResponseEntity<ApiResponse<Product, Object>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<Product, Object>>() {}
        );

        ApiResponse<Product, Object> apiResponse = response.getBody();
        return apiResponse != null ? apiResponse.getData() : null;
    }

    // Lấy sản phẩm liên quan cùng category
    public List<Product> getRelatedProducts(Long currentProductId, Long categoryId, int limit) {
        String url = BASE_URL + PRODUCTS_API_URL + "/related";
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url)
                .queryParam("currentProductId", currentProductId)
                .queryParam("categoryId", categoryId)
                .queryParam("limit", limit);

        ResponseEntity<ApiResponse<List<Product>, Object>> response = restTemplate.exchange(
                builder.toUriString(),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<List<Product>, Object>>() {}
        );

        ApiResponse<List<Product>, Object> apiResponse = response.getBody();
        return apiResponse != null ? apiResponse.getData() : Collections.emptyList();
    }
    public ApiResponse<List<Product>, PageMeta> filterProductsPrice(
            ProductFilter filter, int page, int size, String sortBy, String sortDir) {

        String url = "http://localhost:8080/api/products/filter";

        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url)
                .queryParam("page", page)
                .queryParam("size", size)
                .queryParam("sortBy", sortBy)
                .queryParam("sortDir", sortDir); // ✅ truyền sort direction xuống backend

        if (filter != null) {
            if (filter.getName() != null && !filter.getName().isEmpty()) {
                builder.queryParam("name", filter.getName());
            }
            if (filter.getMinPrice() != null) {
                builder.queryParam("minPrice", filter.getMinPrice());
            }
            if (filter.getMaxPrice() != null) {
                builder.queryParam("maxPrice", filter.getMaxPrice());
            }
            if (filter.getCategoryId() != null) {
                builder.queryParam("categoryId", filter.getCategoryId());
            }
        }

        try {
            ResponseEntity<ApiResponse<List<Product>, PageMeta>> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<List<Product>, PageMeta>>() {}
            );

            return response.getBody();
        } catch (Exception e) {
            System.err.println("ERROR calling filterProductsPrice API: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }


}




