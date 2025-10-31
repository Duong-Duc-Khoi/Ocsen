package com.example.SouvenirAPI.Repository;

import com.example.SouvenirAPI.Models.Product;
import com.example.SouvenirAPI.Models.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    @EntityGraph(attributePaths = {"category", "supplier"})
    Page<Product> findByCategoryIdAndDeletedFalse(Long categoryId, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "supplier"})
    Page<Product> findBySupplierIdAndDeletedFalse(Long supplierId, Pageable pageable);

    @EntityGraph(attributePaths = {"category", "supplier"})
    Page<Product> findByDeletedFalse(Pageable pageable);

    @EntityGraph(attributePaths = {"category", "supplier"})
    <T> Optional<T> findBySupplier(Supplier supplier);

    List<Product> findByCategoryIdAndIdNotAndDeletedFalse(Long categoryId, Long excludeId);
}
