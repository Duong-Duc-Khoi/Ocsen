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
@RequestMapping("/contact")
@RequiredArgsConstructor
public class ContactController {

    private final CategoryService categoryService;

    @GetMapping
    public String contact(Model model) {
        try {
            // Lấy categories cho navbar
            List<Category> categories = categoryService.getAllCategories();
            model.addAttribute("categories", categories);

            return "contact";
        } catch (Exception e) {
            System.err.println("ERROR in ContactController: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Không thể tải trang liên hệ: " + e.getMessage());
            return "contact";
        }
    }
}
