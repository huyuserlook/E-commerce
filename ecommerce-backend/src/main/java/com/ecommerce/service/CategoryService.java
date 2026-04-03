package com.ecommerce.service;

import com.ecommerce.dto.CategoryDTO;
import com.ecommerce.entity.Category;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.exception.ValidationException;
import com.ecommerce.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryDTO createCategory(CategoryDTO categoryDTO) {
        if (categoryDTO.getName() == null || categoryDTO.getName().isBlank()) {
            throw new ValidationException("Ten danh muc khong duoc de trong");
        }

        if (categoryRepository.findByName(categoryDTO.getName()).isPresent()) {
            throw new ValidationException("Danh muc da ton tai");
        }

        Category category = Category.builder()
                .name(categoryDTO.getName())
                .description(categoryDTO.getDescription())
                .iconUrl(categoryDTO.getIconUrl())
                .status(categoryDTO.getStatus() != null ? categoryDTO.getStatus() : Category.CategoryStatus.ACTIVE)
                .build();

        Category saved = categoryRepository.save(category);
        log.info("Created category {}", saved.getName());
        return mapToDTO(saved);
    }

    @Transactional(readOnly = true)
    public CategoryDTO getCategoryById(Long id) {
        return mapToDTO(findCategoryEntity(id));
    }

    @Transactional(readOnly = true)
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        Category category = findCategoryEntity(id);

        if (categoryDTO.getName() != null && !categoryDTO.getName().isBlank()) {
            categoryRepository.findByName(categoryDTO.getName())
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new ValidationException("Danh muc da ton tai");
                    });
            category.setName(categoryDTO.getName());
        }
        if (categoryDTO.getDescription() != null) {
            category.setDescription(categoryDTO.getDescription());
        }
        if (categoryDTO.getIconUrl() != null) {
            category.setIconUrl(categoryDTO.getIconUrl());
        }
        if (categoryDTO.getStatus() != null) {
            category.setStatus(categoryDTO.getStatus());
        }

        Category updated = categoryRepository.save(category);
        log.info("Updated category {}", updated.getName());
        return mapToDTO(updated);
    }

    public void deleteCategory(Long id) {
        Category category = findCategoryEntity(id);
        categoryRepository.delete(category);
        log.info("Deleted category {}", category.getName());
    }

    private Category findCategoryEntity(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Danh muc khong ton tai"));
    }

    private CategoryDTO mapToDTO(Category category) {
        return CategoryDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .iconUrl(category.getIconUrl())
                .status(category.getStatus())
                .createdAt(category.getCreatedAt())
                .build();
    }
}
