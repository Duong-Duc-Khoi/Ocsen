package com.example.Controller;

import com.example.DTO.Category;
import com.example.Service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final CategoryService categoryService;

    @GetMapping
    public String profile(Model model) {
        try {
            // Lấy categories cho navbar
            List<Category> categories = categoryService.getAllCategories();
            model.addAttribute("categories", categories);

            // TODO: Lấy thông tin user từ session/security context
            // Tạm thời hardcode user ID = 1 để test
            model.addAttribute("userId", 1L);

            return "profile";
        } catch (Exception e) {
            System.err.println("ERROR in ProfileController: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Không thể tải trang profile: " + e.getMessage());
            return "profile";
        }
    }
}