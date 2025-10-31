package com.example.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {
    private Long productId;
    private String productName;
    private double priceori;
    private int quantity;
    private double price;
    private String img;


    public double getTotal() {
        return price * quantity;
    }
}
