package com.example.Service;

import com.example.DTO.Category;
import com.example.Reponse.CategoryResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Service
public class CategoryService {

    private final RestTemplate restTemplate;

    public CategoryService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<Category> getAllCategories() {
        String url = "http://localhost:8080/api/categories";
        CategoryResponse response = restTemplate.getForObject(url, CategoryResponse.class);
        if (response != null && response.getStatus() == 200) {
            return response.getData();
        }
        return Collections.emptyList();
    }
}
