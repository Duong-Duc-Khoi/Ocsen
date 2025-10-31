package com.example.SouvenirAPI.Service;

import com.example.SouvenirAPI.DTO.SupplierDTO;
import com.example.SouvenirAPI.Mapper.SupplierMapper;
import com.example.SouvenirAPI.Models.Supplier;
import com.example.SouvenirAPI.Repository.SupplierRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupplierService {
    private final SupplierRepository supplierRepository;
    private final SupplierMapper supplierMapper;

    public List<SupplierDTO> findAll() {
        List<Supplier> suppliers = supplierRepository.findAll();
        return suppliers.stream()
                .map(supplierMapper::toDTO)
                .collect(Collectors.toList());
    }

    public SupplierDTO findById(Long id) {
        return supplierMapper.toDTO(supplierRepository.findById(id).orElse(null));
    }

    public SupplierDTO create(SupplierDTO dto) {
        Supplier supplier = supplierMapper.toEntity(dto);
        supplier.setId(null);
        Supplier savedSupplier = supplierRepository.save(supplier);
        return supplierMapper.toDTO(savedSupplier);
    }

    public SupplierDTO update(Long id, SupplierDTO dto) {
        Supplier existingSupplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy nhà cung cấp với ID: " + id));

        existingSupplier.setName(dto.getName());
        existingSupplier.setContactName(dto.getContactName());
        existingSupplier.setPhone(dto.getPhone());
        existingSupplier.setEmail(dto.getEmail());
        existingSupplier.setAddress(dto.getAddress());
        existingSupplier.setNote(dto.getNote());
        existingSupplier.setStatus(dto.isStatus());

        Supplier updatedSupplier = supplierRepository.save(existingSupplier);
        return supplierMapper.toDTO(updatedSupplier);
    }

    public void delete(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy nhà cung cấp với ID: " + id));
        supplierRepository.delete(supplier);
    }


}
