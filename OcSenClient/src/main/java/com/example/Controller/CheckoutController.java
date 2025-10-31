package com.example.Controller;

import com.example.Service.CheckoutService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    @GetMapping("/checkout")
    public String checkout(HttpServletRequest request) {
        boolean success = checkoutService.checkout(request);
        return success ? "checkout" : "redirect:/auth/login";
    }
}
