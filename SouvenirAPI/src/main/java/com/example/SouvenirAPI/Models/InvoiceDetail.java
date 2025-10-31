package com.example.SouvenirAPI.Models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "invoice_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    private Integer quantity;    // Số lượng sản phẩm
    private Double unitPrice;    // Giá từng sp
    private Double totalPrice;   // Thành tiền (quantity * unitPrice)
}
