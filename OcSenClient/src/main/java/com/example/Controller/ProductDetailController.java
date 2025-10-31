package com.example.Controller;

import com.example.DTO.Product;
import com.example.DTO.Review;
import com.example.Service.ProductService;
import com.example.Service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductDetailController {

    private final ProductService productService;
    private final ReviewService reviewService;

    @GetMapping("/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        try {
            System.out.println("=== DEBUG: Accessing product detail for ID: " + id + " ===");

            // Lấy thông tin chi tiết sản phẩm
            Product product = productService.getProductById(id);
            System.out.println("DEBUG: Product found: " + (product != null ? product.getName() : "null"));

            if (product == null) {
                throw new RuntimeException("Sản phẩm không tồn tại với ID: " + id);
            }

            // Lấy danh sách reviews cho sản phẩm
            List<Review> reviews = reviewService.getReviewsByProductId(id);
            System.out.println("DEBUG: Reviews count: " + (reviews != null ? reviews.size() : "null"));

            // Lấy sản phẩm liên quan (cùng category) - với null check
            List<Product> relatedProducts = Collections.emptyList();
            if (product.getCategoryId() != null) {
                relatedProducts = productService.getRelatedProducts(id, product.getCategoryId(), 4);
            }
            System.out.println("DEBUG: Related products count: " + relatedProducts.size());

            // Tính toán rating trung bình
            double averageRating = 0.0;
            if (reviews != null && !reviews.isEmpty()) {
                averageRating = reviews.stream()
                        .mapToInt(Review::getRating)
                        .average()
                        .orElse(0.0);
            }

            // Đưa dữ liệu vào model
            model.addAttribute("product", product);
            model.addAttribute("reviews", reviews != null ? reviews : Collections.emptyList());
            model.addAttribute("relatedProducts", relatedProducts);
            model.addAttribute("averageRating", averageRating);
            model.addAttribute("reviewCount", reviews != null ? reviews.size() : 0);

            System.out.println("DEBUG: Successfully loaded product detail page");
            return "detail";

        } catch (Exception e) {
            System.err.println("ERROR in ProductDetailController: " + e.getMessage());
            e.printStackTrace();

            model.addAttribute("error", "Không tìm thấy sản phẩm: " + e.getMessage());
            model.addAttribute("productId", id);
            return "error";
        }
    }
}
