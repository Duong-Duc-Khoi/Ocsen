package com.example.SouvenirAPI.Models;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "suppliers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Supplier extends BaseEntity {
    @Column(nullable = false, length = 200)
    private String name;

    private String contactName;
    private String phone;

    @Column(length = 200)
    private String email;

    @Column(length = 300)
    private String address;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(length = 200)
    private String description;

    @Column(length = 200)
    private boolean status;

    @OneToMany(mappedBy = "supplier")
    private List<Product> products = new ArrayList<>();

    @OneToMany(mappedBy = "supplier")
    private List<ProductSupplier> productSuppliers = new ArrayList<>();
}