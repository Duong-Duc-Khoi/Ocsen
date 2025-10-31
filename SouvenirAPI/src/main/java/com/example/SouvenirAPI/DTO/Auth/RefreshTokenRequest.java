package com.example.SouvenirAPI.DTO.Auth;

import lombok.Data;

@Data
public class RefreshTokenRequest {
    private String refreshToken;
}