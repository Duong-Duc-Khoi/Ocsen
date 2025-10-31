package com.example.SouvenirAPI.Mapper;

import com.example.SouvenirAPI.DTO.Carts.CartDTO;
import com.example.SouvenirAPI.Models.Cart;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {CartItemMapper.class})
public interface CartMapper {

    @Mapping(source = "user.id", target = "userId")
    CartDTO toDTO(Cart cart);

    @Mapping(source = "userId", target = "user.id")
    Cart toEntity(CartDTO dto);
}
