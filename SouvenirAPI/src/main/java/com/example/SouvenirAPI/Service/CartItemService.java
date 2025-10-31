package com.example.SouvenirAPI.Service;

import com.example.SouvenirAPI.DTO.Carts.CartItemDTO;
import com.example.SouvenirAPI.Mapper.CartItemMapper;
import com.example.SouvenirAPI.Models.Cart;
import com.example.SouvenirAPI.Models.CartItem;
import com.example.SouvenirAPI.Models.Product;
import com.example.SouvenirAPI.Repository.CartItemRepository;
import com.example.SouvenirAPI.Repository.CartRepository;
import com.example.SouvenirAPI.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.NestedRuntimeException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartItemService {

    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final  CartItemMapper cartItemMapper;

    public List<CartItemDTO> findAll() {
        return cartItemRepository.findAll().stream()
                .map(cartItemMapper::toDTO)
                .collect(Collectors.toList());
    }

    public CartItemDTO findById(Long id) {
        CartItem item = cartItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mục giỏ hàng với ID: " + id) {
                });
        return cartItemMapper.toDTO(item);
    }

    public CartItemDTO create(CartItemDTO dto) {
        CartItem item = cartItemMapper.toEntity(dto);
        item.setId(null);
        CartItem saved = cartItemRepository.save(item);
        return cartItemMapper.toDTO(saved);
    }

    public CartItemDTO update(Long id, CartItemDTO dto) {
        CartItem existing = cartItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mục giỏ hàng với ID: " + id));

        existing.setQuantity(dto.getQuantity());
        existing.setPrice(dto.getPrice());

        CartItem saved = cartItemRepository.save(existing);
        return cartItemMapper.toDTO(saved);
    }

    public void delete(Long id) {
        CartItem item = cartItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy mục giỏ hàng với ID: " + id));
        cartItemRepository.delete(item);
    }
    public CartItemDTO addToCart(Long userId, CartItemDTO dto) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng của người dùng ID: " + userId));

        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm ID: " + dto.getProductId()));

        // Kiểm tra nếu sản phẩm đã có trong giỏ → cộng thêm
        Optional<CartItem> existingOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId());
        CartItem item;

        if (existingOpt.isPresent()) {
            item = existingOpt.get();
            item.setQuantity(item.getQuantity() + dto.getQuantity());
        } else {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setPriceori(product.getPrice());
            item.setQuantity(dto.getQuantity());
            if (product.getDiscountPrice() != null ) {
                item.setPrice(product.getDiscountPrice());
            } else {
                item.setPrice(product.getPrice());
            }
        }

        CartItem saved = cartItemRepository.save(item);
        return cartItemMapper.toDTO(saved);
    }

    // ✅ 2. Cập nhật số lượng sản phẩm
    public CartItemDTO updateQuantity(Long userId, Long productId, int quantity) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng của người dùng ID: " + userId));

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại trong giỏ hàng"));

        item.setQuantity(quantity);
        CartItem saved = cartItemRepository.save(item);
        return cartItemMapper.toDTO(saved);
    }

    // ✅ 3. Xóa 1 sản phẩm khỏi giỏ
    public void removeItem(Long userId, Long productId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng của người dùng ID: " + userId));

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại trong giỏ hàng"));

        cartItemRepository.delete(item);
    }

    // ✅ 4. Xóa toàn bộ giỏ hàng
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng của người dùng ID: " + userId));

        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        cartItemRepository.deleteAll(items);
    }
    public List<CartItemDTO> getCartItemsByUser(Long userId) {
        // 🔹 Lấy giỏ hàng của user
        var cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng của user ID: " + userId));

        // 🔹 Lấy các CartItem trong giỏ hàng đó
        List<CartItem> items = cartItemRepository.findByCartIdAndStatus(cart.getId(),"IN_CART");

        // 🔹 Chuyển sang DTO
        return items.stream()
                .map(cartItemMapper::toDTO)
                .collect(Collectors.toList());
    }

}
