package com.example.SouvenirAPI.Service;

import com.example.SouvenirAPI.DTO.Auth.ResetPasswordRequest;
import com.example.SouvenirAPI.DTO.Auth.UserRegister;
import com.example.SouvenirAPI.Enums.Role;
import com.example.SouvenirAPI.Models.User;
import com.example.SouvenirAPI.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CartService cartService;

    public String createUser(UserRegister dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email is already in use");
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("Username is already in use");
        }
        if (userRepository.existsByPhone(dto.getPhone())) {
            throw new RuntimeException("Phone is already in use");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole(Role.USER);
        userRepository.save(user);

        cartService.createUser(user);

        return "User created successfully";
    }

    public boolean resetPassword(ResetPasswordRequest rq) {
        User user = userRepository.findById(rq.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setPasswordHash(passwordEncoder.encode(rq.getNewPassword()));
        userRepository.save(user);
        return true;
    }
}