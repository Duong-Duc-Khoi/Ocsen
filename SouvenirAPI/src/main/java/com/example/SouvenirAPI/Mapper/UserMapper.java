package com.example.SouvenirAPI.Mapper;

import com.example.SouvenirAPI.DTO.UserDTO;
import com.example.SouvenirAPI.Models.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    //Entity -> DTO
    @Mapping(source = "passwordHash", target = "password")
    UserDTO mapToDTO(User user);

    //dto -> entity
    @Mapping(source = "password", target = "passwordHash")
    @Mapping(target = "carts", ignore = true)          // tránh map list con
    @Mapping(target = "socialId", ignore = true)       // có thể set sau
    @Mapping(target = "authProvider", ignore = true)   // mặc định LOCAL
    User mapToUser(UserDTO userDTO);
}

