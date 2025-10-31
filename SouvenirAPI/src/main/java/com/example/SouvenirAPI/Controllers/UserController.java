package com.example.SouvenirAPI.Controllers;

import com.example.SouvenirAPI.DTO.UserDTO;
import com.example.SouvenirAPI.Mapper.UserMapper;
import com.example.SouvenirAPI.Service.UserService;
import com.example.SouvenirAPI.Utils.ApiResponse;
import com.example.SouvenirAPI.Utils.Jwts.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping("/id/{id}")
    public ResponseEntity<ApiResponse<UserDTO>> getUser(@PathVariable Long id) {
        UserDTO userDTO = userService.findById(id);
        return ApiResponse.success(userDTO, "Success");
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<ApiResponse<UserDTO>> getUserByUsername(@PathVariable String username) {
        UserDTO userDTO = userService.findByUsername(username);
        return ApiResponse.success(userDTO, "Success");
    }

}
