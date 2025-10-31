package com.example.SouvenirAPI.Mapper;

import com.example.SouvenirAPI.DTO.ReviewDTO;
import com.example.SouvenirAPI.Models.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.name", target = "userName")
    @Mapping(source = "user.email", target = "userEmail")
    ReviewDTO toDTO(Review review);

    @Mapping(target = "product", ignore = true)
    @Mapping(target = "user", ignore = true)
    Review toEntity(ReviewDTO reviewDTO);
}
