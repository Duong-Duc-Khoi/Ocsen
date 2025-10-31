package com.example.SouvenirAPI.Mapper;

import com.example.SouvenirAPI.DTO.Carts.CartItemDTO;
import com.example.SouvenirAPI.Models.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartItemMapper {

    @Mapping(source = "cart.id", target = "cartId")
    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    CartItemDTO toDTO(CartItem cartItem);

    @Mapping(source = "cartId", target = "cart.id")
    @Mapping(source = "productId", target = "product.id")
    CartItem toEntity(CartItemDTO dto);
}
