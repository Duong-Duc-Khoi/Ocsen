package com.example.Controller;

import com.example.DTO.PageMeta;
import com.example.DTO.Product;
import com.example.DTO.ProductFilter;
import com.example.Service.ProductService;
import com.example.Utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/test-api")
@RequiredArgsConstructor
public class TestApiController {

    private final ProductService productService;

    @GetMapping("/products")
    public String testProducts(@RequestParam(defaultValue = "1") Long categoryId) {
        try {
            System.out.println("=== TEST API: categoryId=" + categoryId + " ===");

            ProductFilter filter = new ProductFilter();
            filter.setCategoryId(categoryId);

            ApiResponse<List<Product>, PageMeta> response = productService.filterProducts(filter, 0, 12);

            StringBuilder result = new StringBuilder();
            result.append("API Response Status: ").append(response != null ? "SUCCESS" : "NULL").append("\n");

            if (response != null) {
                result.append("Data: ").append(response.getData() != null ? response.getData().size() + " products" : "NULL").append("\n");
                result.append("Meta: ").append(response.getMeta() != null ? "not null" : "NULL").append("\n");

                if (response.getData() != null && !response.getData().isEmpty()) {
                    result.append("First product: ").append(response.getData().get(0).getName()).append("\n");
                }
            }

            return result.toString();

        } catch (Exception e) {
            return "ERROR: " + e.getMessage() + "\nStack: " + e.getClass().getSimpleName();
        }
    }

    @GetMapping("/category")
    public String testCategory(@RequestParam(defaultValue = "1") Long categoryId) {
        try {
            System.out.println("=== TEST CATEGORY: categoryId=" + categoryId + " ===");

            ProductFilter filter = new ProductFilter();
            filter.setCategoryId(categoryId);

            ApiResponse<List<Product>, PageMeta> response = productService.filterProducts(filter, 0, 12);

            StringBuilder result = new StringBuilder();
            result.append("Category Test Results:\n");
            result.append("API Response: ").append(response != null ? "SUCCESS" : "NULL").append("\n");

            if (response != null) {
                List<Product> products = response.getData();
                PageMeta meta = response.getMeta();

                result.append("Products: ").append(products != null ? products.size() : "NULL").append("\n");
                result.append("Meta: ").append(meta != null ? "not null" : "NULL").append("\n");

                if (meta != null) {
                    result.append("Total Elements: ").append(meta.getTotalElements()).append("\n");
                    result.append("Total Pages: ").append(meta.getTotalPages()).append("\n");
                }

                if (products != null && !products.isEmpty()) {
                    result.append("Products List:\n");
                    for (int i = 0; i < Math.min(3, products.size()); i++) {
                        Product p = products.get(i);
                        result.append("- ").append(p.getName()).append(" (ID: ").append(p.getId()).append(")\n");
                    }
                }
            }

            return result.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR: " + e.getMessage() + "\nCause: " + (e.getCause() != null ? e.getCause().getMessage() : "null");
        }
    }
}
