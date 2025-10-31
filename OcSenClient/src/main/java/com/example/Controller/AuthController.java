package com.example.Controller;

import com.example.DTO.*;
import com.example.Service.AuthService;
import com.example.Service.CartMergeApiService;
import com.example.Service.CartService;
import com.example.Utils.ApiResponse;
import com.example.Utils.JwtUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;
    private final CartMergeApiService cartMergeApiService;
    private final CartService cartService;

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new LoginRequest());
        }
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "register";
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm(Model model) {
        if (!model.containsAttribute("email")) {
            model.addAttribute("email", "");
        }
        return "forgot-password";
    }

    @GetMapping("/reset-password")
    public String showResetForm(@RequestParam String email,
                                @RequestParam String token,
                                Model model) {
        model.addAttribute("email", email);
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/login")
    public String processLogin(@ModelAttribute LoginRequest loginRequest,
                               RedirectAttributes redirectAttributes,
                               HttpServletResponse response) {
        try {
            JwtResponse jwtResponse = authService.login(loginRequest);
            if (jwtResponse == null || jwtResponse.getToken() == null) {
                redirectAttributes.addFlashAttribute("error", "Đăng nhập thất bại");
                return "redirect:/auth/login";
            }
            JwtUtil.addSecureJwtCookie(response, jwtResponse.getToken(), 1000 * 60 * 60 * 10);


            // ✅ Gộp giỏ hàng local (cookie) vào tài khoản
            List<CartItem> localCart = cartService.getAll(); // Giỏ hàng từ session
            log.debug("Cart: {}", localCart.size());
            if (!localCart.isEmpty()) {
                Long userId = JwtUtil.getId(jwtResponse.getToken()); // 🔹 Lấy user ID từ JWT

                boolean merged = cartMergeApiService.mergeCart(userId, localCart); // 🔹 Gọi API merge 1 lần duy nhất

                if (merged) {
                    cartService.clear(); // ✅ Xóa giỏ hàng local sau khi merge thành công
                } else {
                    System.err.println("❌ Merge giỏ hàng thất bại!");
                }
            }


            return "redirect:/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi đăng nhập, vui lòng thử lại.");
            return "redirect:/auth/login";
        }
    }


    @PostMapping("/register")
    public String processRegister(@ModelAttribute RegisterRequest registerRequest,
                                  RedirectAttributes redirectAttributes) {
        String response = authService.register(registerRequest);
        // Kiểm tra status code hoặc message từ API
        if (response.equals("User created successfully") ) {
            redirectAttributes.addFlashAttribute("success", "Đăng ký thành công!");
            return "redirect:/auth/login";
        } else {
            redirectAttributes.addFlashAttribute("error", "Đăng ký thất bại. Vui lòng kiểm tra lại.");
            redirectAttributes.addFlashAttribute("registerRequest", registerRequest);
            return "redirect:/auth/register";
        }
    }


    @PostMapping("/forgot-password")
    public String handleForgot(@RequestParam String email,
                               RedirectAttributes redirectAttributes) {
        boolean exists = authService.checkEmailExists(email);
        if (exists) {
            authService.sendResetLink(email);
            redirectAttributes.addFlashAttribute("success", "Thành công! Vui lòng kiểm tra email của bạn.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Email không tồn tại!");
            redirectAttributes.addFlashAttribute("email", email);
        }
        return "redirect:/auth/forgot-password";
    }

    @PostMapping("/reset-password")
    public String handleReset(@ModelAttribute ResetPasswordRequest form,
                              RedirectAttributes redirectAttributes) {
        ResponseEntity<String> response = authService.resetPassword(form);
        if (response.getStatusCode().is2xxSuccessful()) {
            redirectAttributes.addFlashAttribute("success", response.getBody());
        } else {
            redirectAttributes.addFlashAttribute("error", response.getBody());
            redirectAttributes.addFlashAttribute("email", form.getEmail());
            redirectAttributes.addFlashAttribute("token", form.getToken());
        }
        return "redirect:/auth/login";
    }

}
