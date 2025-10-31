package com.example.Controller;

import com.example.DTO.Category;
import com.example.DTO.PageMeta;
import com.example.DTO.Product;
import com.example.DTO.ProductFilter;
import com.example.Service.CategoryService;
import com.example.Service.ProductService;
import com.example.Utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/search")
@RequiredArgsConstructor
@Slf4j
public class SearchController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping
    public String search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(required = false) String eventTag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model) {

        try {
            // Xử lý từ khóa tìm kiếm tiếng Việt
            String searchTerm = "";
            if (q != null && !q.trim().isEmpty()) {
                searchTerm = normalizeVietnamese(q.trim());
            } else if (name != null && !name.trim().isEmpty()) {
                searchTerm = normalizeVietnamese(name.trim());
            }

            log.info("=== Search Request: q='{}', normalized='{}', categoryId={}, page={} ===",
                    q, searchTerm, categoryId, page);

            // Lấy categories
            List<Category> categories = categoryService.getAllCategories();
            log.debug("Categories loaded: {}", categories != null ? categories.size() : 0);

            // Tạo filter
            ProductFilter filter = new ProductFilter();
            filter.setName(searchTerm);
            filter.setMinPrice(minPrice);
            filter.setMaxPrice(maxPrice);
            filter.setCategoryId(categoryId);
            filter.setSupplierId(supplierId);
            filter.setEventTag(eventTag);

            log.info("Filter: name='{}', categoryId={}, price=[{}, {}]",
                    searchTerm, categoryId, minPrice, maxPrice);

            // Lấy sản phẩm
            ApiResponse<List<Product>, PageMeta> response =
                    productService.filterProducts(filter, page, size);

            List<Product> products = (response != null && response.getData() != null) ?
                    response.getData() : Collections.emptyList();
            PageMeta meta = (response != null && response.getMeta() != null) ?
                    response.getMeta() : new PageMeta();

            log.info("Products found: {}, Total: {}",
                    products.size(), meta.getTotalElements());

            // Tìm category được chọn
            Category selectedCategory = null;
            if (categoryId != null && categories != null) {
                selectedCategory = categories.stream()
                        .filter(cat -> cat.getId().equals(categoryId))
                        .findFirst()
                        .orElse(null);
            }

            // Thống kê
            long totalResults = meta.getTotalElements();
            boolean hasResults = totalResults > 0;
            boolean searchPerformed = !searchTerm.isEmpty() || categoryId != null ||
                    minPrice != null || maxPrice != null;

            // Add to model
            model.addAttribute("categories", categories != null ? categories : Collections.emptyList());
            model.addAttribute("products", products);
            model.addAttribute("meta", meta);
            model.addAttribute("currentPage", page);
            model.addAttribute("selectedCategory", selectedCategory);

            // Search parameters - giữ nguyên q gốc để hiển thị, searchTerm để tìm kiếm
            model.addAttribute("q", q != null ? q : "");
            model.addAttribute("name", searchTerm);
            model.addAttribute("minPrice", minPrice);
            model.addAttribute("maxPrice", maxPrice);
            model.addAttribute("categoryId", categoryId);
            model.addAttribute("supplierId", supplierId);
            model.addAttribute("eventTag", eventTag);
            model.addAttribute("sortBy", sortBy);
            model.addAttribute("sortDir", sortDir);

            // Statistics
            model.addAttribute("totalResults", totalResults);
            model.addAttribute("hasResults", hasResults);
            model.addAttribute("searchPerformed", searchPerformed);

            log.info("=== Search completed: {} results ===", totalResults);

            return "search";

        } catch (Exception e) {
            log.error("Error in search controller: ", e);

            model.addAttribute("error", "Đã xảy ra lỗi khi tìm kiếm. Vui lòng thử lại.");
            model.addAttribute("categories", Collections.emptyList());
            model.addAttribute("products", Collections.emptyList());
            model.addAttribute("meta", new PageMeta());
            model.addAttribute("q", q != null ? q : "");
            model.addAttribute("name", "");
            model.addAttribute("hasResults", false);
            model.addAttribute("searchPerformed", false);
            model.addAttribute("totalResults", 0);

            return "search";
        }
    }

    /**
     * Normalize Vietnamese text để tìm kiếm tốt hơn
     */
    private String normalizeVietnamese(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        try {
            // Trim và chuẩn hóa khoảng trắng
            String normalized = text.trim().replaceAll("\\s+", " ");

            // Log để debug
            log.debug("Normalized '{}' to '{}'", text, normalized);

            return normalized;
        } catch (Exception e) {
            log.warn("Could not normalize text: {}", text, e);
            return text.trim();
        }
    }

    /**
     * Loại bỏ dấu tiếng Việt để tìm kiếm linh hoạt hơn (optional)
     */
    private String removeVietnameseAccents(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        // Normalize Unicode để tách dấu khỏi chữ cái
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);

        // Loại bỏ các dấu (combining marks)
        return normalized.replaceAll("\\p{M}", "");
    }
}
