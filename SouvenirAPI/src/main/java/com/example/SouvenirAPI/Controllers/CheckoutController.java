package com.example.SouvenirAPI.Controllers;

import com.example.SouvenirAPI.Service.CheckoutService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping("/{userId}")
    public ResponseEntity<Void> checkout(@PathVariable Long userId,
                                         @RequestParam(required = false) String address) {
        checkoutService.createOrderFromCart(userId, address);
        return ResponseEntity.ok().build(); // ✅ chỉ trả 200 OK, không body
    }
}
