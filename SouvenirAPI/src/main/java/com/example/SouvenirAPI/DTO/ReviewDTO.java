package com.example.SouvenirAPI.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewDTO {
    private Long id;
    private String comment;
    private Integer rating;
    private Long productId;
    private Long userId;
    private String userName;
    private String userEmail;
}
