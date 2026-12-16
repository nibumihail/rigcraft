package com.rigcraft.service;

import com.rigcraft.entity.Category;
import com.rigcraft.exception.BusinessException;
import com.rigcraft.exception.ResourceNotFoundException;
import com.rigcraft.repository.CategoryRepository;
import com.rigcraft.repository.ComponentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ComponentRepository componentRepository;

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
    }

    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria cu ID " + id + " nu exista."));
    }

    @Transactional
    public Category create(String name, String description) {
        String trimmedName = name == null ? "" : name.trim();
        if (trimmedName.isEmpty()) {
            throw new BusinessException("Numele categoriei este obligatoriu.");
        }
        if (categoryRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new BusinessException("Categoria '" + trimmedName + "' exista deja.");
        }

        Category category = Category.builder()
                .name(trimmedName)
                .description(description != null ? description.trim() : null)
                .build();
        return categoryRepository.save(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = findById(id);
        if (!componentRepository.findByCategoryId(id).isEmpty()) {
            throw new BusinessException("Nu poti sterge categoria '" + category.getName() + "' deoarece contine componente.");
        }
        categoryRepository.delete(category);
    }
}