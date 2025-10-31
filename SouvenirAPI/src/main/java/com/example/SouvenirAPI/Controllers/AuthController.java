package com.example.SouvenirAPI.Controllers;

import com.example.SouvenirAPI.DTO.Auth.JwtResponse;
import com.example.SouvenirAPI.DTO.Auth.RefreshTokenRequest;
import com.example.SouvenirAPI.DTO.Auth.ResetPasswordRequest;
import com.example.SouvenirAPI.DTO.Auth.UserRegister;
//import com.example.SouvenirAPI.Mapper.UserMapper;
import com.example.SouvenirAPI.Service.AuthService;
import com.example.SouvenirAPI.Service.UserService;
import com.example.SouvenirAPI.Utils.ApiResponse;
import com.example.SouvenirAPI.Utils.Jwts.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final JwtService jwtService;
    private final UserService userService;
    //  private final UserMapper userMapper;

    @PostMapping("/register")
    public String register(@Valid @RequestBody UserRegister dto) {
        return authService.createUser(dto);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(@Valid @RequestBody ResetPasswordRequest dto) {
        authService.resetPassword(dto);
        return ApiResponse.success("Password reset successfully");
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest dto) {
        JwtResponse response =jwtService.refreshToken(dto);
        return ResponseEntity.ok(response);
    }
}
