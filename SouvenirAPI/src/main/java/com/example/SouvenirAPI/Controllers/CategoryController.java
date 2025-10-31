package com.example.SouvenirAPI.Controllers;

import com.example.SouvenirAPI.DTO.CategoryDTO;
import com.example.SouvenirAPI.Service.CategoryService;
import com.example.SouvenirAPI.Utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryDTO>>> getAllCategories() {
        List<CategoryDTO> categories = categoryService.findAll();
        return ApiResponse.success(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryDTO>> getCategoryById(@PathVariable Long id) {
        CategoryDTO category = categoryService.findById(id);
        return ApiResponse.success(category);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryDTO>> createCategory(@RequestBody CategoryDTO dto) {
        CategoryDTO created = categoryService.create(dto);
        return ApiResponse.success(created,201, "Created");
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryDTO>> updateCategory(@PathVariable Long id, @RequestBody CategoryDTO dto) {
        CategoryDTO updated = categoryService.update(id, dto);
        return ApiResponse.success(updated, HttpStatus.UPGRADE_REQUIRED.value(), "Success");
    }

    @GetMapping("/check-name")
    public ResponseEntity<?> checkNameExist(@RequestParam String name) {
        boolean exists = categoryService.existsByName(name);
        return ApiResponse.success(exists);
    }
}