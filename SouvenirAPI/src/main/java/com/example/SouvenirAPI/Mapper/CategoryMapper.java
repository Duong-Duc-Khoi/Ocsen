package com.example.SouvenirAPI.Mapper;

import com.example.SouvenirAPI.DTO.CategoryDTO;
import com.example.SouvenirAPI.Models.Category;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryMapper INSTANCE = Mappers.getMapper(CategoryMapper.class);

    CategoryDTO toDTO(Category category);

    Category toEntity(CategoryDTO categoryDTO);
}
