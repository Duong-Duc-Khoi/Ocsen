package com.example.SouvenirAPI.Models;

import com.example.SouvenirAPI.Enums.PaymentMethod;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Số hóa đơn (mã duy nhất)
    @Column(nullable = false, unique = true)
    private String invoiceNumber;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;   // Người mua

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order; // Liên kết với đơn hàng (nếu có)

    private LocalDateTime issueDate;  // Ngày phát hành

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;  // Phương thức thanh toán

    private Double totalAmount;  // Tổng tiền sau VAT, giảm giá

    private Double tax;          // Thuế VAT
    private Double discount;     // Giảm giá

    private String status;       // Paid / Unpaid / Canceled
}

