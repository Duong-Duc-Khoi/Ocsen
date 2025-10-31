package com.example.SouvenirAPI.Repository;

import com.example.SouvenirAPI.Models.Cart;
import com.example.SouvenirAPI.Models.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    // ✅ tìm 1 CartItem theo Cart và productId
    Optional<CartItem> findByCartAndProductId(Cart cart, Long productId);

    // ✅ (nếu cần) lấy danh sách CartItem theo Cart
    List<CartItem> findByCart(Cart cart);
    List<CartItem> findByCart_UserId(Long userId);
    List<CartItem> findByCartId(Long cartId);
    Optional<CartItem> findByCartIdAndProductId(Long cartId, Long productId);
    List<CartItem> findByCartIdAndStatus(Long cartId, String status);

}
