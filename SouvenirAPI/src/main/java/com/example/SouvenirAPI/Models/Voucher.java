package com.example.SouvenirAPI.Models;

import com.example.SouvenirAPI.Enums.DiscountType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vouchers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Voucher extends BaseEntity {
    @Column(nullable = false, length = 50, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DiscountType discountType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal discountValue;

    @Column(length = 100)
    private String event;

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    private Integer usageLimit;

    private Integer usedCount = 0;
}