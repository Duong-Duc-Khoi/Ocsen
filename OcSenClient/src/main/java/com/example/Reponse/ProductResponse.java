package com.example.Reponse;

import com.example.DTO.Product;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ProductResponse {
    private int status;
    private String message;
    private List<Product> data;

    // getters & setters
}

