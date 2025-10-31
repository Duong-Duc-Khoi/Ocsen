package com.example.SouvenirAPI.Controllers;

import com.example.SouvenirAPI.DTO.Carts.CartDTO;
import com.example.SouvenirAPI.Service.CartService;
import com.example.SouvenirAPI.Utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CartDTO>> getCartById(@PathVariable Long id) {
        CartDTO cart = cartService.findById(id);
        return ApiResponse.success(cart, HttpStatus.OK.value(), "Chi tiết giỏ hàng");
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CartDTO>> createCart(@RequestBody CartDTO dto) {
        CartDTO created = cartService.create(dto);
        return ApiResponse.success(created, HttpStatus.CREATED.value(), "Tạo giỏ hàng thành công");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCart(@PathVariable Long id) {
        cartService.delete(id);
        return ApiResponse.success(null, HttpStatus.NO_CONTENT.value(), "Xóa giỏ hàng thành công");
    }

    @PostMapping("/{cartId}/items")
    public ResponseEntity<ApiResponse<CartDTO>> addItemToCart(
            @PathVariable Long cartId,
            @RequestParam Long productId,
            @RequestParam int quantity) {
        CartDTO updatedCart = cartService.addItemToCart(cartId, productId, quantity);
        return ApiResponse.success(updatedCart, HttpStatus.OK.value(), "Thêm sản phẩm vào giỏ thành công");
    }

    @PutMapping("/{cartId}/items/{productId}")
    public ResponseEntity<ApiResponse<CartDTO>> updateItemQuantity(
            @PathVariable Long cartId,
            @PathVariable Long productId,
            @RequestParam int quantity) {
        CartDTO updatedCart = cartService.updateItemQuantity(cartId, productId, quantity);
        return ApiResponse.success(updatedCart, HttpStatus.OK.value(), "Cập nhật số lượng thành công");
    }

    @DeleteMapping("/{cartId}/items/{productId}")
    public ResponseEntity<ApiResponse<CartDTO>> removeItemFromCart(
            @PathVariable Long cartId,
            @PathVariable Long productId) {
        CartDTO updatedCart = cartService.removeItemFromCart(cartId, productId);
        return ApiResponse.success(updatedCart, HttpStatus.OK.value(), "Xóa sản phẩm khỏi giỏ thành công");
    }


}
