package com.example.SouvenirAPI.Service;

import com.example.SouvenirAPI.DTO.UserDTO;
import com.example.SouvenirAPI.Mapper.UserMapper;
import com.example.SouvenirAPI.Models.User;
import com.example.SouvenirAPI.Repository.UserRepository;
import com.example.SouvenirAPI.Utils.Jwts.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.nio.channels.AcceptPendingException;
import java.nio.file.AccessDeniedException;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserDTO findById(Long id) {
        return userMapper.mapToDTO(
                userRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("User not found"))
        );
    }

    public UserDTO findByUsername(String username) {
        return userMapper.mapToDTO(
                userRepository.findByUsername(username)
                        .orElseThrow(() -> new RuntimeException("User not found"))
        );
    }

    public UserDTO updateUser(Long id, UserDTO userDTO) throws AccessDeniedException {
        Long currentUserId = JwtService.getCurrentUserId();
        if (id != currentUserId) {
            throw new AccessDeniedException("Bạn không có quyền thay đổi thông tin người dùng !");
        }
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        existingUser = new User();
        existingUser.setName(userDTO.getName());
        existingUser.setPhone(userDTO.getPhone());
        existingUser.setAddress(userDTO.getAddress());

        User savedUser = userRepository.save(existingUser);
        return userMapper.mapToDTO(savedUser);
    }
}