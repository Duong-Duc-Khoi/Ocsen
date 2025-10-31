package com.example.Controller;

import com.example.DTO.CartItem;
import com.example.DTO.Category;
import com.example.DTO.Product;
import com.example.Service.CartApiService;
import com.example.Service.CategoryService;
import com.example.Service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private static final Logger log = LoggerFactory.getLogger(CartController.class);
    private final CartApiService cartApiService;
    private final ProductService productService;
    private final CategoryService categoryService;

    // ✅ 1. Hiển thị giỏ hàng (ưu tiên DB nếu đã đăng nhập)
    @GetMapping("/list")
    public String showCart(HttpServletRequest request, HttpSession session, Model model) {
        List<CartItem> cartItems = cartApiService.getCartItems(request, session);
        double total = cartApiService.getTotal(cartItems);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("total", total);

        // Sidebar category
        List<Category> categories = categoryService.getAllCategories();
        model.addAttribute("categories", categories);

        return "cart";
    }

    // ✅ 2. Thêm sản phẩm vào giỏ
    @PostMapping("/add")
    @ResponseBody
    public Map<String, Object> addToCart(
            @RequestParam Long productId,
            @RequestParam String name,
            @RequestParam double priceori,
            @RequestParam double price,
            @RequestParam(defaultValue = "1") int quantity,
            @RequestParam(required = false) String img,
            HttpServletRequest request,
            HttpSession session
    ) {
        CartItem newItem = new CartItem(productId, name,priceori,quantity, price, img);
        cartApiService.addToCart(request, session, newItem);

        List<CartItem> updatedCart = cartApiService.getCartItems(request, session);
        int totalCount = updatedCart.stream().mapToInt(CartItem::getQuantity).sum();

        Map<String, Object> res = new HashMap<>();
        res.put("message", "Đã thêm vào giỏ hàng!");
        res.put("count", totalCount);
        return res;
    }

    // ✅ 3. Xóa 1 sản phẩm
    @GetMapping("/remove/{id}")
    public String removeItem(@PathVariable Long id, HttpServletRequest request, HttpSession session) {
        cartApiService.removeItem(request, session, id);
        return "redirect:/cart/list";
    }

    // ✅ 4. Xóa toàn bộ giỏ hàng
    @GetMapping("/clear")
    public String clearCart(HttpServletRequest request, HttpSession session) {
        cartApiService.clear(request, session);
        return "redirect:/cart/list";
    }

    @PostMapping("/update")
    public String updateQuantity(
            @RequestParam Long productId,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Integer quantity,
            HttpServletRequest request,
            HttpSession session
    ) {
        List<CartItem> cart = cartApiService.getCartItems(request, session);

        for (CartItem item : cart) {
            if (item.getProductId().equals(productId)) {
                Product product = productService.getProductById(productId);
                int available = product.getStock();
                int newQty = item.getQuantity();

                if ("plus".equals(action)) newQty++;
                else if ("minus".equals(action) && newQty > 1) newQty--;
                else if (quantity != null) newQty = quantity;

                if (newQty > available) newQty = available;

                // ✅ Cập nhật qua API (hoặc session)
                cartApiService.updateQuantity(request, session, productId, newQty);
                break;
            }
        }

        return "redirect:/cart/list";
    }
}