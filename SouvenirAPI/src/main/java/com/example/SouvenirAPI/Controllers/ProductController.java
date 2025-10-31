package com.example.SouvenirAPI.Controllers;

import com.example.SouvenirAPI.DTO.PageMetaDTO;
import com.example.SouvenirAPI.DTO.Products.ProductDTO;
import com.example.SouvenirAPI.DTO.Products.ProductFilterDTO;
import com.example.SouvenirAPI.Service.ProductService;
import com.example.SouvenirAPI.Utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> getAllProducts(Pageable pageable) {
        Page<ProductDTO> products = productService.findAll(pageable);
        return ApiResponse.success(products, HttpStatus.OK.value(), "Danh sách sản phẩm");
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> getActiveProducts(Pageable pageable) {
        Page<ProductDTO> products = productService.findAllNotDeleted(pageable);
        return ApiResponse.success(products, HttpStatus.OK.value(), "Danh sách sản phẩm chưa xóa");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDTO>> getProductById(@PathVariable Long id) {
        ProductDTO product = productService.findById(id);
        return ApiResponse.success(product, HttpStatus.OK.value(), "Chi tiết sản phẩm");
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductDTO>> createProduct(@RequestBody ProductDTO dto) {
        ProductDTO created = productService.create(dto);
        return ApiResponse.success(created, HttpStatus.CREATED.value(), "Tạo sản phẩm thành công");
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDTO>> updateProduct(@PathVariable Long id, @RequestBody ProductDTO dto) {
        ProductDTO updated = productService.update(id, dto);
        return ApiResponse.success(updated, HttpStatus.OK.value(), "Cập nhật sản phẩm thành công");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        return ApiResponse.success(null, HttpStatus.OK.value(), "Xóa sản phẩm thành công");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/restore")
    public ResponseEntity<ApiResponse<ProductDTO>> restoreProduct(@PathVariable Long id) {
        ProductDTO restored = productService.restore(id);
        return ApiResponse.success(restored, HttpStatus.OK.value(), "Khôi phục sản phẩm thành công");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/restore")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> restoreProducts(@RequestBody List<Long> ids) {
        List<ProductDTO> restored = productService.restoreAll(ids);
        return ApiResponse.success(restored, HttpStatus.OK.value(), "Khôi phục sản phẩm thành công");
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> getProductsByCategory(@PathVariable Long categoryId, Pageable pageable) {
        Page<ProductDTO> products = productService.findByCategory(categoryId, pageable);
        return ApiResponse.success(products, HttpStatus.OK.value(), "Lọc theo danh mục");
    }

    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<ApiResponse<Page<ProductDTO>>> getProductsBySupplier(@PathVariable Long supplierId, Pageable pageable) {
        Page<ProductDTO> products = productService.findBySupplier(supplierId, pageable);
        return ApiResponse.success(products, HttpStatus.OK.value(), "Lọc theo nhà cung cấp");
    }

    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> filterProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false, defaultValue = "discountPrice") String sortBy,     // thêm trường sắp xếp
            @RequestParam(required = false, defaultValue = "asc") String sortDir,
            Pageable pageable) {

        ProductFilterDTO filter = new ProductFilterDTO();
        filter.setName(name);
        filter.setMinPrice(minPrice);
        filter.setMaxPrice(maxPrice);
        filter.setCategoryId(categoryId);

        Sort sort = Sort.by(sortBy);
        if (sortDir.equalsIgnoreCase("desc")) {
            sort = sort.descending();
        } else {
            sort = sort.ascending();
        }

        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);

        // ✅ Gọi service để lọc & sắp xếp
        Page<ProductDTO> page = productService.filterProducts(filter, sortedPageable);

        PageMetaDTO meta = PageMetaDTO.builder()
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .numberOfElements(page.getNumberOfElements())
                .sort(page.getSort())
                .build();

        return ApiResponse.success(page.getContent(), 200, "Lọc nâng cao", meta);
    }

    @GetMapping("/related")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getRelatedProducts(
            @RequestParam Long currentProductId,
            @RequestParam Long categoryId,
            @RequestParam(defaultValue = "4") int limit) {

        List<ProductDTO> relatedProducts = productService.findRelatedProducts(currentProductId, categoryId, limit);
        return ApiResponse.success(relatedProducts, HttpStatus.OK.value(), "Sản phẩm liên quan");
    }



}
