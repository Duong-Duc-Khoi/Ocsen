package com.example.Controller;


import com.example.DTO.*;
import com.example.Service.CategoryService;
import com.example.Service.ProductService;
import com.example.Service.UserService;
import com.example.Utils.ApiResponse;
import com.example.Utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class HomeController {

    private final CategoryService categoryService;
    private final ProductService productService;
    private final UserService userService;

    @GetMapping
    public String home(
            @RequestParam(required = false, defaultValue = "") String name,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size,
            HttpServletRequest request,
            Model model) {
        String token = JwtUtil.extractTokenFromCookies(request);
        log.info("JWT token: {}", token);

        if (token != null && JwtUtil.validateToken(token)) {
            String username = JwtUtil.getUsernameFromToken(token);
            if (username != null) {
                User user = userService.findByUsername(username, token);
                model.addAttribute("currentUser", user);
                log.info("User: {} logged in", username);
            } else {
                model.addAttribute("currentUser", null);
            }
        } else {
            model.addAttribute("currentUser", null);
        }

        List<Category> categories = categoryService.getAllCategories();

        ProductFilter filter = new ProductFilter();
        filter.setName(name);
        filter.setMinPrice(minPrice);
        filter.setMaxPrice(maxPrice);
        filter.setCategoryId(categoryId);

        ApiResponse<List<Product>, PageMeta> response = productService.filterProducts(filter, page, size);
        PageMeta meta = response.getMeta();
        if (meta == null) {
            meta = new PageMeta();
            meta.setFirst(true);
            meta.setLast(true);
            meta.setTotalPages(1);
        }

        List<String> carouselImages = List.of(
                "/img/ocsen.png",
                "/img/banner1.png",
                "/img/a3.jpg"
        );

        model.addAttribute("categories", categories);
        model.addAttribute("products", response.getData());
        model.addAttribute("meta", response.getMeta());
        model.addAttribute("currentPage", page);
        model.addAttribute("carouselImages", carouselImages);

        return "index";
    }

}
