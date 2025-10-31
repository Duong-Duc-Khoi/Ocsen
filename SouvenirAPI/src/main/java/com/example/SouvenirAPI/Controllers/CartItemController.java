package com.example.SouvenirAPI.Controllers;

import com.example.SouvenirAPI.DTO.Carts.CartItemDTO;
import com.example.SouvenirAPI.Service.CartItemService;
import com.example.SouvenirAPI.Service.CartMergeService;
import com.example.SouvenirAPI.Utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart-items")
@RequiredArgsConstructor
public class CartItemController {

    private final CartItemService cartItemService;
    private final CartMergeService cartMergeService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CartItemDTO>>> getAllItems() {
        List<CartItemDTO> items = cartItemService.findAll();
        return ApiResponse.success(items, HttpStatus.OK.value(), "Danh sách mục giỏ hàng");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CartItemDTO>> getItemById(@PathVariable Long id) {
        CartItemDTO item = cartItemService.findById(id);
        return ApiResponse.success(item, HttpStatus.OK.value(), "Chi tiết mục giỏ hàng");
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CartItemDTO>> createItem(@RequestBody CartItemDTO dto) {
        CartItemDTO created = cartItemService.create(dto);
        return ApiResponse.success(created, HttpStatus.CREATED.value(), "Thêm mục giỏ hàng thành công");
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CartItemDTO>> updateItem(@PathVariable Long id, @RequestBody CartItemDTO dto) {
        CartItemDTO updated = cartItemService.update(id, dto);
        return ApiResponse.success(updated, HttpStatus.OK.value(), "Cập nhật mục giỏ hàng thành công");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteItem(@PathVariable Long id) {
        cartItemService.delete(id);
        return ApiResponse.success(null, HttpStatus.NO_CONTENT.value(), "Xóa mục giỏ hàng thành công");
    }
    @PostMapping("actions/merge")
    public ResponseEntity<ApiResponse<String>> mergeCart(
            @RequestParam Long userId,
            @RequestBody List<CartItemDTO> items) {
        cartMergeService.mergeCart(items, userId);
        return ApiResponse.success("Đã gộp giỏ hàng thành công!", HttpStatus.OK.value(), "Merge success");
    }
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<CartItemDTO>>> getCartItemsByUser(@PathVariable Long userId) {
        try {
            List<CartItemDTO> items = cartItemService   .getCartItemsByUser(userId);
            return ApiResponse.success(items, HttpStatus.OK.value(), "Lấy giỏ hàng theo user thành công");
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage(), HttpStatus.NOT_FOUND.value(), null);

        }
    }
    // ✅ Thêm sản phẩm vào giỏ hàng
    @PostMapping("/add")
    public ResponseEntity<ApiResponse<CartItemDTO>> addToCart(
            @RequestParam Long userId,
            @RequestBody CartItemDTO dto) {
        try {
            CartItemDTO added = cartItemService.addToCart(userId, dto);
            return ApiResponse.success(added, HttpStatus.OK.value(), "Thêm sản phẩm vào giỏ hàng thành công");
        } catch (Exception e) {
            return ApiResponse.error("Lỗi khi thêm sản phẩm: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }

    // ✅ Cập nhật số lượng sản phẩm trong giỏ hàng
    @PutMapping("/update")
    public ResponseEntity<ApiResponse<CartItemDTO>> updateQuantity(
            @RequestBody CartItemDTO dto) {
        try {
            CartItemDTO updated = cartItemService.updateQuantity(dto.getUserId(), dto.getProductId(), dto.getQuantity());
            return ApiResponse.success(updated, HttpStatus.OK.value(), "Cập nhật số lượng thành công");
        } catch (Exception e) {
            return ApiResponse.error("Lỗi khi cập nhật số lượng: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }

    // ✅ Xóa 1 sản phẩm khỏi giỏ hàng
    @DeleteMapping("/remove")
    public ResponseEntity<ApiResponse<Void>> removeItem(
            @RequestParam Long userId,
            @RequestParam Long productId) {
        try {
            cartItemService.removeItem(userId, productId);
            return ApiResponse.success(null, HttpStatus.OK.value(), "Xóa sản phẩm khỏi giỏ hàng thành công");
        } catch (Exception e) {
            return ApiResponse.error("Lỗi khi xóa sản phẩm: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }

    // ✅ Xóa toàn bộ giỏ hàng của người dùng
    @DeleteMapping("/clear")
    public ResponseEntity<ApiResponse<Void>> clearCart(@RequestParam Long userId) {
        try {
            cartItemService.clearCart(userId);
            return ApiResponse.success(null, HttpStatus.OK.value(), "Đã xóa toàn bộ giỏ hàng");
        } catch (Exception e) {
            return ApiResponse.error("Lỗi khi xóa toàn bộ giỏ hàng: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }



}
