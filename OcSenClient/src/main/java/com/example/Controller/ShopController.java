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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
@Controller
@RequestMapping("/shop")
@RequiredArgsConstructor
public class ShopController {

    private final CategoryService categoryService;
    private final ProductService productService;

    @GetMapping()
    public String shop(
            @RequestParam(required = false, defaultValue = "") String name,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size,
            @RequestParam(required = false, defaultValue = "discountPrice") String sortBy,   // ✅ thêm sortBy
            @RequestParam(required = false) String sortDir,    // ✅ thêm sortDir
            Model model) {

        // ✅ Lấy danh mục hiển thị sidebar
        List<Category> categories = categoryService.getAllCategories();

        // ✅ Tạo filter
        ProductFilter filter = new ProductFilter();
        filter.setName(name);
        filter.setMinPrice(minPrice);
        filter.setMaxPrice(maxPrice);
        filter.setCategoryId(categoryId);

        // ✅ Gọi service với phân trang + sắp xếp
        ApiResponse<List<Product>, PageMeta> response =
                productService.filterProductsPrice(filter, page, size, sortBy, sortDir);

        // ✅ Đưa dữ liệu vào model cho Thymeleaf
        model.addAttribute("categories", categories);
        model.addAttribute("products", response.getData());
        model.addAttribute("meta", response.getMeta());
        model.addAttribute("currentPage", page);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("size", size);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);

        return "shop";
    }
}