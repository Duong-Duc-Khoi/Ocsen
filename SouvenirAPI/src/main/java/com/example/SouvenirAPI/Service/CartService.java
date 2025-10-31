package com.example.SouvenirAPI.Service;

import com.example.SouvenirAPI.DTO.Carts.CartDTO;
import com.example.SouvenirAPI.Mapper.CartMapper;
import com.example.SouvenirAPI.Models.Cart;
import com.example.SouvenirAPI.Models.CartItem;
import com.example.SouvenirAPI.Models.Product;
import com.example.SouvenirAPI.Models.User;
import com.example.SouvenirAPI.Repository.CartRepository;
import com.example.SouvenirAPI.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    private final CartMapper cartMapper;

    public CartDTO findById(Long id) {
        Cart cart = cartRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng với ID: " + id));
        return cartMapper.toDTO(cart);
    }

    public CartDTO create(CartDTO dto) {
        Cart cart = cartMapper.toEntity(dto);
        cart.setId(null);
        Cart saved = cartRepository.save(cart);
        return cartMapper.toDTO(saved);
    }
    public CartDTO createUser(User userId) {
        Cart cart = new Cart();
        cart.setUser(userId);
        Cart saved = cartRepository.save(cart);
        return cartMapper.toDTO(saved);
    }

    public void delete(Long id) {
        Cart cart = cartRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng với ID: " + id));
        cartRepository.delete(cart);
    }

    public CartDTO addItemToCart(Long cartId, Long productId, int quantity) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setPriceori(product.getPrice());
            newItem.setQuantity(quantity);
            newItem.setPrice(product.getPrice());
            cart.getItems().add(newItem);
        }

        Cart saved = cartRepository.save(cart);
        return cartMapper.toDTO(saved);
    }

    public CartDTO updateItemQuantity(Long cartId, Long productId, int quantity) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng"));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại trong giỏ"));

        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            item.setQuantity(quantity);
        }

        Cart saved = cartRepository.save(cart);
        return cartMapper.toDTO(saved);
    }

    public CartDTO removeItemFromCart(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng"));

        boolean removed = cart.getItems().removeIf(item -> item.getProduct().getId().equals(productId));

        if (!removed) {
            throw new RuntimeException("Sản phẩm không tồn tại trong giỏ");
        }

        Cart saved = cartRepository.save(cart);
        return cartMapper.toDTO(saved);
    }



}
