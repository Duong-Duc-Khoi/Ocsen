package com.example.SouvenirAPI.Service;

import com.example.SouvenirAPI.DTO.Products.ProductDTO;
import com.example.SouvenirAPI.DTO.Products.ProductFilterDTO;
import com.example.SouvenirAPI.Mapper.ProductMapper;
import com.example.SouvenirAPI.Repository.ProductRepository;
import com.example.SouvenirAPI.Models.Category;
import com.example.SouvenirAPI.Models.Product;
import com.example.SouvenirAPI.Models.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    private final ProductMapper productMapper;

    public Page<ProductDTO> findAll(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(productMapper::toDTO);
    }

    public Page<ProductDTO> findAllNotDeleted(Pageable pageable) {
        return productRepository.findByDeletedFalse(pageable)
                .map(productMapper::toDTO);
    }

    public ProductDTO findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        // Trigger lazy loading để đảm bảo category và supplier được load
        if (product.getCategory() != null) {
            product.getCategory().getName(); // Trigger lazy loading
        }
        if (product.getSupplier() != null) {
            product.getSupplier().getName(); // Trigger lazy loading
        }

        return productMapper.toDTO(product);
    }

    public ProductDTO create(ProductDTO dto) {
        Product product = productMapper.toEntity(dto);
        product.setId(null);
        Product saved = productRepository.save(product);
        return productMapper.toDTO(saved);
    }

    public ProductDTO update(Long id, ProductDTO dto) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        existing.setName(dto.getName());
        existing.setDescription(dto.getDescription());
        existing.setPrice(dto.getPrice());
        existing.setDiscountPrice(dto.getDiscountPrice());
        existing.setStock(dto.getStock());
        existing.setEventTag(dto.getEventTag());
        existing.setImageUrl(dto.getImageUrl());

        if (dto.getCategoryId() != null) {
            Category category = new Category();
            category.setId(dto.getCategoryId());
            existing.setCategory(category);
        }

        if (dto.getSupplierId() != null) {
            Supplier supplier = new Supplier();
            supplier.setId(dto.getSupplierId());
            existing.setSupplier(supplier);
        }
        existing.setDeleted(dto.getDeleted());

        Product saved = productRepository.save(existing);
        return productMapper.toDTO(saved);
    }

    public void delete(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        product.setDeleted(true);
        productRepository.save(product);
    }

    public ProductDTO restore(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        if (!Boolean.TRUE.equals(product.getDeleted())) {
            throw new IllegalStateException("Sản phẩm chưa bị xóa");
        }

        product.setDeleted(false);
        Product restored = productRepository.save(product);
        return productMapper.toDTO(restored);
    }


    public Page<ProductDTO> findByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryIdAndDeletedFalse(categoryId, pageable)
                .map(productMapper::toDTO);
    }

    public Page<ProductDTO> findBySupplier(Long supplierId, Pageable pageable) {
        return productRepository.findBySupplierIdAndDeletedFalse(supplierId, pageable)
                .map(productMapper::toDTO);
    }

    public Page<ProductDTO> filterProducts(ProductFilterDTO filter, Pageable pageable) {
        Specification<Product> spec = (root, query, cb) -> cb.conjunction();

        if (filter.getName() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), "%" + filter.getName().toLowerCase() + "%"));
        }

        if (filter.getMinPrice() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("discountPrice"), filter.getMinPrice()));
        }

        if (filter.getMaxPrice() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("discountPrice"), filter.getMaxPrice()));
        }

        if (filter.getEventTag() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("eventTag"), filter.getEventTag()));
        }

        if (filter.getCategoryId() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("category").get("id"), filter.getCategoryId()));
        }

        if (filter.getSupplierId() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("supplier").get("id"), filter.getSupplierId()));
        }

        return productRepository.findAll(spec, pageable)
                .map(productMapper::toDTO);
    }

    public List<ProductDTO> restoreAll(List<Long> ids) {
        List<Product> products = productRepository.findAllById(ids);

        List<ProductDTO> restoredList = new ArrayList<>();

        for (Product product : products) {
            if (Boolean.TRUE.equals(product.getDeleted())) {
                product.setDeleted(false);
                Product restored = productRepository.save(product);
                restoredList.add(productMapper.toDTO(restored));
            }
        }

        return restoredList;
    }

    public List<ProductDTO> findRelatedProducts(Long currentProductId, Long categoryId, int limit) {
        List<Product> relatedProducts = productRepository.findByCategoryIdAndIdNotAndDeletedFalse(
                categoryId, currentProductId);

        return relatedProducts.stream()
                .limit(limit)
                .map(productMapper::toDTO)
                .toList();
    }
    public int getStockByProductId(Long productId) {
        ProductDTO product = findById(productId);
        return product != null && product.getStock() != null ? product.getStock() : 0;
    }


}
