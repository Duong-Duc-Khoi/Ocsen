package com.example.DTO;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductFilter {
    private String name;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String eventTag;
    private Long categoryId;
    private Long supplierId;
    private String sortBy;
    private String sortDir;
}