package com.example.SouvenirAPI.DTO.Products;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductFilterDTO {
    private String name;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String eventTag;
    private Long categoryId;
    private Long supplierId;
}
