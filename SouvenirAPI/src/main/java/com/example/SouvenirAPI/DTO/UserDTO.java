package com.example.SouvenirAPI.DTO;

import com.example.SouvenirAPI.Enums.Role;
import lombok.*;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class UserDTO {
    private long id;
    private String username;
    private String password;
    private String name;
    private String email;
    private String phone;
    private String address;
    private Role role;
}
