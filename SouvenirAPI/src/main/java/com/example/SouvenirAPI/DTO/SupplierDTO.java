package com.example.SouvenirAPI.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SupplierDTO {
    private Long id;
    private String name;
    private String contactName;
    private String phone;
    private String email;
    private String address;
    private String note;
    private String description;
    private boolean status;
}
