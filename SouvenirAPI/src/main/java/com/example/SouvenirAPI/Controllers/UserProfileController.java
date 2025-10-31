package com.example.SouvenirAPI.Controllers;

import com.example.SouvenirAPI.DTO.UserProfileDTO;
import com.example.SouvenirAPI.Service.UserProfileService;
import com.example.SouvenirAPI.Utils.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Slf4j
public class UserProfileController {

    private final UserProfileService userProfileService;

    /**
     * Lấy thông tin profile của user hiện tại
     */
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserProfileDTO>> getUserProfile(@PathVariable Long userId) {
        try {
            UserProfileDTO profile = userProfileService.getUserProfile(userId);
            return ApiResponse.success(profile, HttpStatus.OK.value(), "Lấy thông tin profile thành công");
        } catch (RuntimeException e) {
            log.error("Error getting user profile: {}", e.getMessage());
            return ApiResponse.error(e.getMessage(), HttpStatus.NOT_FOUND.value(), null);
        } catch (Exception e) {
            log.error("Unexpected error getting user profile: {}", e.getMessage());
            return ApiResponse.error("Lỗi hệ thống", HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }

    /**
     * Cập nhật thông tin profile
     */
    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserProfileDTO>> updateProfile(
            @PathVariable Long userId,
            @Valid @RequestBody UserProfileDTO.UpdateProfileDTO updateDTO) {
        try {
            UserProfileDTO updatedProfile = userProfileService.updateProfile(userId, updateDTO);
            return ApiResponse.success(updatedProfile, HttpStatus.OK.value(), "Cập nhật profile thành công");
        } catch (RuntimeException e) {
            log.error("Error updating profile: {}", e.getMessage());
            return ApiResponse.error(e.getMessage(), HttpStatus.BAD_REQUEST.value(), null);
        } catch (Exception e) {
            log.error("Unexpected error updating profile: {}", e.getMessage());
            return ApiResponse.error("Lỗi hệ thống", HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }

    /**
     * Đổi mật khẩu
     */
    @PostMapping("/{userId}/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @PathVariable Long userId,
            @Valid @RequestBody UserProfileDTO.ChangePasswordDTO changePasswordDTO) {
        try {
            userProfileService.changePassword(userId, changePasswordDTO);
            return ApiResponse.success(null, HttpStatus.OK.value(), "Đổi mật khẩu thành công");
        } catch (RuntimeException e) {
            log.error("Error changing password: {}", e.getMessage());
            return ApiResponse.error(e.getMessage(), HttpStatus.BAD_REQUEST.value(), null);
        } catch (Exception e) {
            log.error("Unexpected error changing password: {}", e.getMessage());
            return ApiResponse.error("Lỗi hệ thống", HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }

    /**
     * Kiểm tra email có tồn tại không
     */
//    @GetMapping("/{userId}/check-email")
//    public ResponseEntity<ApiResponse<Boolean>> checkEmailExists(
//            @PathVariable Long userId,
//            @RequestParam String email) {
//        try {
//            boolean exists = userProfileService.isEmailExistsForOtherUser(email, userId);
//            return ApiResponse.success(exists, HttpStatus.OK.value(),
//                    exists ? "Email đã tồn tại" : "Email có thể sử dụng");
//        } catch (Exception e) {
//            log.error("Error checking email: {}", e.getMessage());
//            return ApiResponse.error("Lỗi hệ thống", HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
//        }
//    }

    /**
     * Kiểm tra username có tồn tại không
     */
    @GetMapping("/{userId}/check-username")
    public ResponseEntity<ApiResponse<Boolean>> checkUsernameExists(
            @PathVariable Long userId,
            @RequestParam String username) {
        try {
            boolean exists = userProfileService.isUsernameExistsForOtherUser(username, userId);
            return ApiResponse.success(exists, HttpStatus.OK.value(),
                    exists ? "Tên đăng nhập đã tồn tại" : "Tên đăng nhập có thể sử dụng");
        } catch (Exception e) {
            log.error("Error checking username: {}", e.getMessage());
            return ApiResponse.error("Lỗi hệ thống", HttpStatus.INTERNAL_SERVER_ERROR.value(), null);
        }
    }
}