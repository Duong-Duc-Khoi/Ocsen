package com.example.SouvenirAPI.Service;

import com.example.SouvenirAPI.Models.*;
import com.example.SouvenirAPI.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository; // ✅ Thêm dòng này

    /**
     * Tạo order từ giỏ hàng của userId.
     */
    @Transactional
    public Order createOrderFromCart(Long userId, String shippingAddress) {
        // Tìm user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user với id: " + userId));

        // Tìm cart
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giỏ hàng cho user: " + userId));

        // Lấy các cart item
        List<CartItem> cartItems = cartItemRepository.findByCart(cart);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Giỏ hàng trống");
        }

        // Tính tổng tiền
        BigDecimal total = cartItems.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Tạo order
        Order order = new Order();
        order.setUser(user);
        order.setTotalPrice(total);
        order.setShippingAddress(shippingAddress != null ? shippingAddress : "Chưa có địa chỉ");
        orderRepository.save(order);

        // ✅ Tạo order items và cập nhật tồn kho sản phẩm
        for (CartItem item : cartItems) {
            Product product = item.getProduct();

            // ✅ Kiểm tra tồn kho trước khi trừ
            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("Sản phẩm " + product.getName() + " không đủ hàng!");
            }

            // ✅ Giảm tồn kho
//            product.setStock(product.getStock() - item.getQuantity());
//            productRepository.save(product);

            // ✅ Tạo order item
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(item.getPrice());
            order.getItems().add(orderItem);
        }

        // Lưu order kèm các order items (cascade = ALL)
        orderRepository.save(order);

        // Xóa cart sau khi tạo đơn
        cartItemRepository.deleteAll(cartItems);

        return order;
    }
}
