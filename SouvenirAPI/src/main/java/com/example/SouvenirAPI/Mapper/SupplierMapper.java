package com.example.SouvenirAPI.Mapper;

import com.example.SouvenirAPI.DTO.SupplierDTO;
import com.example.SouvenirAPI.Models.Supplier;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface SupplierMapper {

    SupplierMapper INSTANCE = Mappers.getMapper(SupplierMapper.class);

    SupplierDTO toDTO(Supplier supplier);

    Supplier toEntity(SupplierDTO dto);
}