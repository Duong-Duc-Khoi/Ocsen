package com.example.SouvenirAPI.Mapper;


import com.example.SouvenirAPI.DTO.Products.ProductDTO;
import com.example.SouvenirAPI.Models.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);

    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    @Mapping(source = "supplier.id", target = "supplierId")
    @Mapping(source = "supplier.name", target = "supplierName")
    @Mapping(source = "deleted", target = "deleted")
    ProductDTO toDTO(Product product);

    @Mapping(source = "categoryId", target = "category.id")
    @Mapping(source = "supplierId", target = "supplier.id")
    @Mapping(source = "deleted", target = "deleted")
    Product toEntity(ProductDTO dto);
}

