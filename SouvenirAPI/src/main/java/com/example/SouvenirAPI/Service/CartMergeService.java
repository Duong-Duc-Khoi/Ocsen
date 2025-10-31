package com.example.SouvenirAPI.Service;

import com.example.SouvenirAPI.DTO.Carts.CartItemDTO;
import com.example.SouvenirAPI.Models.Cart;
import com.example.SouvenirAPI.Models.CartItem;
import com.example.SouvenirAPI.Models.Product;
import com.example.SouvenirAPI.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartMergeService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public void mergeCart(List<CartItemDTO> sessionItems, Long userId) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart userCart = cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });

        for (CartItemDTO dto : sessionItems) {
            var existing = cartItemRepository.findByCartAndProductId(userCart, dto.getProductId());
            if (existing.isPresent()) {
                CartItem item = existing.get();
                item.setQuantity(item.getQuantity() + dto.getQuantity());
                cartItemRepository.save(item);
            } else {
                Product product = productRepository.findById(dto.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found"));
                CartItem newItem = new CartItem();
                newItem.setCart(userCart);
                newItem.setProduct(product);
                newItem.setPriceori(dto.getPriceori());
                newItem.setQuantity(dto.getQuantity());
                newItem.setPrice(dto.getPrice());
                cartItemRepository.save(newItem);
            }
        }
    }
}
