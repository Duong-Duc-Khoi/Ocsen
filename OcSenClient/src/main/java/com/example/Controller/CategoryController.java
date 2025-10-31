package com.example.Controller;

import com.example.DTO.Category;
import com.example.DTO.PageMeta;
import com.example.DTO.Product;
import com.example.DTO.ProductFilter;
import com.example.Service.CategoryService;
import com.example.Service.ProductService;
import com.example.Utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping("/{id}")
    public String categoryProducts(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "") String name,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {

        try {
            System.out.println("=== DEBUG CategoryController: categoryId=" + id + " ===");

            // Lấy tất cả categories cho sidebar
            List<Category> categories = categoryService.getAllCategories();
            System.out.println("DEBUG: Categories count: " + (categories != null ? categories.size() : "null"));

            // Tạo filter với categoryId được chỉ định
            ProductFilter filter = new ProductFilter();
            filter.setName(name);
            filter.setMinPrice(minPrice);
            filter.setMaxPrice(maxPrice);
            filter.setCategoryId(id);
            System.out.println("DEBUG: Filter categoryId: " + filter.getCategoryId());

            // Lấy sản phẩm theo category
            ApiResponse<List<Product>, PageMeta> response = productService.filterProducts(filter, page, size);
            System.out.println("DEBUG: API Response: " + (response != null ? "not null" : "null"));
            System.out.println("DEBUG: Products count: " + (response != null && response.getData() != null ? response.getData().size() : "null"));

            // Tìm category hiện tại để hiển thị tên
            Category currentCategory = categories.stream()
                    .filter(cat -> cat.getId().equals(id))
                    .findFirst()
                    .orElse(null);

            // Đưa vào model
            model.addAttribute("categories", categories);
            model.addAttribute("products", response.getData());
            model.addAttribute("meta", response.getMeta());
            model.addAttribute("currentPage", page);
            model.addAttribute("currentCategory", currentCategory);
            model.addAttribute("categoryId", id);

            // Thêm filter parameters để giữ lại trong form
            model.addAttribute("name", name);
            model.addAttribute("minPrice", minPrice);
            model.addAttribute("maxPrice", maxPrice);

            return "category"; // Sử dụng template đẹp và an toàn

        } catch (Exception e) {
            System.err.println("ERROR in CategoryController: " + e.getMessage());
            e.printStackTrace();

            model.addAttribute("error", "Không thể tải sản phẩm của danh mục: " + e.getMessage());
            model.addAttribute("categoryId", id);
            return "error";
        }
    }
}
