package com.example.SouvenirAPI.Service;

import com.example.SouvenirAPI.DTO.CategoryDTO;
import com.example.SouvenirAPI.Mapper.CategoryMapper;
import com.example.SouvenirAPI.Mapper.SupplierMapper;
import com.example.SouvenirAPI.Models.Category;
import com.example.SouvenirAPI.Models.Supplier;
import com.example.SouvenirAPI.Repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public List<CategoryDTO> findAll() {
        List<Category> categoryList = categoryRepository.findAll();
        return categoryList.stream()
                .map(categoryMapper::toDTO)
                .collect(Collectors.toList());
    }

    public CategoryDTO findById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));
        return categoryMapper.toDTO(category);
    }

    public CategoryDTO create(CategoryDTO dto) {
        Category category = categoryMapper.toEntity(dto);
        category.setId(null);
        Category saved = categoryRepository.save(category);
        return categoryMapper.toDTO(saved);
    }

    public CategoryDTO update(Long id, CategoryDTO dto) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + id));

        Category updated = new Category();
        updated.setName(dto.getName());
        updated.setDescription(dto.getDescription());

        Category saved = categoryRepository.save(updated);
        return categoryMapper.toDTO(saved);
    }

    public boolean existsByName(String name) {
        Category existing = categoryRepository.findByName(name)   .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với tên: " + name));

        return existing != null; // true nếu tìm thấy, false nếu không
    }

}
