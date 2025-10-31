package Controllers;

import DTO.ApiResponse;
import DTO.PageMetaDTO;
import DTO.PageResponse;
import DTO.Product;
import Services.ProductService;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.util.List;

@Slf4j
public class ProductController {
    private final ProductService productService;

    public ProductController() {
        this.productService = new ProductService();
    }

    /**
     * Lấy danh sách sản phẩm có phân trang (có thể có tìm kiếm)
     *
     * @return
     */


    /**
     * Lấy tổng số trang cho phân trang
     */
    public int getTotalPages(int pageSize) {
        try {
            PageResponse<Product> pageResponse = productService.getAllProducts(0, pageSize);
            if (pageResponse.getMeta() != null) {
                return pageResponse.getMeta().getTotalPages();
            }
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 1;
        }
    }


    /**
     *Xóa sản phẩm theo ID (API DELETE)
     */
    public void deleteProduct(Long id) {
        try {
            productService.deleteProduct(id);
            JOptionPane.showMessageDialog(null, "🗑️ Đã chuyển sản phẩm vào thùng rác!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi khi xóa sản phẩm!");
        }
    }

    /**
     * Khôi phục sản phẩm (API PATCH)
     */
//    public void restoreProduct(Long id) {
//        try {
//            productService.restoreProduct(id);
//            JOptionPane.showMessageDialog(null, "Khôi phục sản phẩm thành công!");
//        } catch (Exception e) {
//            e.printStackTrace();
//            JOptionPane.showMessageDialog(null, "Lỗi khi khôi phục sản phẩm!");
//        }
//    }

    /**
     *  Xóa vĩnh viễn sản phẩm (nếu bạn có endpoint riêng cho xóa cứng)
     */
    public void deletePermanently(Long id) {
        try {
            // Nếu backend chưa có DELETE cứng thì bạn có thể dùng lại API /api/products/{id}
            // hoặc tạo thêm endpoint riêng: /api/products/{id}/permanent
            productService.deleteProduct(id);
            JOptionPane.showMessageDialog(null, "Xóa vĩnh viễn sản phẩm thành công!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi khi xóa vĩnh viễn sản phẩm!");
        }
    }

    /**
     * Tạo mới sản phẩm
     */
    public void createProduct(Product product) {
        try {
            productService.createProduct(product);
            JOptionPane.showMessageDialog(null, "Thêm sản phẩm thành công!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi khi thêm sản phẩm!");
        }
    }

    /**
     * Cập nhật sản phẩm
     */
    public void updateProduct(Long id, Product product) {
        try {
            productService.updateProduct(id, product);
            JOptionPane.showMessageDialog(null, "Cập nhật sản phẩm thành công!");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi khi cập nhật sản phẩm!");
        }
    }

    public Product findOneProduct(long idProduct) {
        try {
            return productService.getProductById(idProduct);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Lỗi khi xem sản phẩm!");
        }
        return null;
    }

    // --- Lấy sản phẩm kèm phân trang ---
    public ApiResponse<List<Product>> loadFilteredProducts(String keyword, int page, int size) {
        return productService.getFilteredProducts(keyword, page, size);
    }


    // --- Lấy sản phẩm theo ID (nếu cần sửa) ---
    public Product getProductById(Long id) {
        ApiResponse<List<Product>> resp = productService.getFilteredProducts("", 1, 1000); // lấy tạm 1000 sp
        if (resp != null && resp.getData() != null) {
            return resp.getData().stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
        }
        return null;
    }

    // --- Optional: lấy total pages trực tiếp ---
    public int getTotalPages(String keyword, int pageSize) {
        ApiResponse<List<Product>> resp = productService.getFilteredProducts(keyword, 1, pageSize);
        if (resp != null && resp.getMeta() != null) {
            return resp.getMeta().getTotalPages();
        }
        return 1;
    }
}
