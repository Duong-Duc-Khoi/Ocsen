package com.example.SouvenirAPI.Service;

import com.example.SouvenirAPI.DTO.UserProfileDTO;
import com.example.SouvenirAPI.Models.User;
import com.example.SouvenirAPI.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Lấy thông tin profile của user
     */
    public UserProfileDTO getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        return UserProfileDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .name(user.getName())
                .phone(user.getPhone())
                .address(user.getAddress())
                .role(user.getRole())
                .build();
    }

    /**
     * Cập nhật thông tin profile
     */
    @Transactional
    public UserProfileDTO updateProfile(Long userId, UserProfileDTO.UpdateProfileDTO updateDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        // Cập nhật thông tin
        user.setName(updateDTO.getName());
        user.setPhone(updateDTO.getPhone());
        user.setAddress(updateDTO.getAddress());

        User savedUser = userRepository.save(user);
        log.info("Updated profile for user: {}", savedUser.getUsername());

        return getUserProfile(savedUser.getId());
    }

    /**
     * Đổi mật khẩu
     */
    @Transactional
    public void changePassword(Long userId, UserProfileDTO.ChangePasswordDTO changePasswordDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        // Kiểm tra mật khẩu hiện tại
        if (!passwordEncoder.matches(changePasswordDTO.getCurrentPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Mật khẩu hiện tại không đúng");
        }

        // Kiểm tra mật khẩu mới và xác nhận
        if (!changePasswordDTO.getNewPassword().equals(changePasswordDTO.getConfirmPassword())) {
            throw new RuntimeException("Mật khẩu mới và xác nhận mật khẩu không khớp");
        }

        // Cập nhật mật khẩu mới
        user.setPasswordHash(passwordEncoder.encode(changePasswordDTO.getNewPassword()));

        userRepository.save(user);
        log.info("Changed password for user: {}", user.getUsername());
    }

    /**
     * Kiểm tra email đã tồn tại (trừ user hiện tại)
     */
//    public boolean isEmailExistsForOtherUser(String email, Long currentUserId) {
//        return userRepository.findByEmail(email)
//                .map(user -> !user.getId().equals(currentUserId))
//                .orElse(false);
//    }

    /**
     * Kiểm tra username đã tồn tại (trừ user hiện tại)
     */
    public boolean isUsernameExistsForOtherUser(String username, Long currentUserId) {
        return userRepository.findByUsername(username)
                .map(user -> !user.getId().equals(currentUserId))
                .orElse(false);
    }
}