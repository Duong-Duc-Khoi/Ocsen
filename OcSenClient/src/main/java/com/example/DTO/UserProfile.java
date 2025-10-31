package com.example.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfile {

    private Long id;
    private String username;
    private String email;
    private String name;
    private String phone;
    private String address;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // DTO cho cập nhật profile
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateProfileDTO {
        private String name;
        private String phone;
        private String address;
    }

    // DTO cho đổi mật khẩu
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChangePasswordDTO {
        private String currentPassword;
        private String newPassword;
        private String confirmPassword;
    }
}