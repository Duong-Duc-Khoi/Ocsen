package com.example.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Setter
@Getter
public class LoginRequest {
    private String username;
    private String password;
}
