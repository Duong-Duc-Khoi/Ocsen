package com.example.DTO;

import com.example.Enums.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class User {
    private long id;
    private String username;
    private String password;
    private String name;
    private String email;
    private String phone;
    private String address;
    private Role role;
}
//
