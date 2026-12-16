package com.rigcraft.service;

import com.rigcraft.dto.ComponentRequest;
import com.rigcraft.entity.Category;
import com.rigcraft.entity.Component;
import com.rigcraft.entity.ConditionType;
import com.rigcraft.exception.BusinessException;
import com.rigcraft.exception.ResourceNotFoundException;
import com.rigcraft.repository.BuildItemRepository;
import com.rigcraft.repository.CategoryRepository;
import com.rigcraft.repository.ComponentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComponentService {

    private final ComponentRepository componentRepository;
    private final CategoryRepository categoryRepository;
    private final BuildItemRepository buildItemRepository;

    @Transactional(readOnly = true)
    public List<Component> findAll() {
        return componentRepository.findAllWithCategory();
    }

    @Transactional(readOnly = true)
    public Component findById(Long id) {
        return componentRepository.findByIdWithCategory(id)
                .orElseThrow(() -> new ResourceNotFoundException("Componenta cu ID " + id + " nu exista."));
    }

    @Transactional(readOnly = true)
    public List<Component> filter(String keyword, Long categoryId, ConditionType conditionType) {
        List<Component> components = (keyword != null && !keyword.isBlank())
                ? componentRepository.searchByKeyword(keyword.trim())
                : componentRepository.findAllWithCategory();

        return components.stream()
                .filter(c -> categoryId == null || c.getCategory().getId().equals(categoryId))
                .filter(c -> conditionType == null || c.getConditionType() == conditionType)
                .toList();
    }

    @Transactional
    public Component create(ComponentRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria selectata nu exista."));

        Component component = Component.builder()
                .name(request.getName().trim())
                .brand(request.getBrand().trim())
                .specs(request.getSpecs() != null ? request.getSpecs().trim() : null)
                .conditionType(request.getConditionType())
                .tdpWatts(request.getTdpWatts())
                .purchasePrice(request.getPurchasePrice())
                .stockQuantity(request.getStockQuantity())
                .category(category)
                .build();

        return componentRepository.save(component);
    }

    @Transactional
    public Component update(Long id, ComponentRequest request) {
        Component component = findById(id);
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria selectata nu exista."));

        component.setName(request.getName().trim());
        component.setBrand(request.getBrand().trim());
        component.setSpecs(request.getSpecs() != null ? request.getSpecs().trim() : null);
        component.setConditionType(request.getConditionType());
        component.setTdpWatts(request.getTdpWatts());
        component.setPurchasePrice(request.getPurchasePrice());
        component.setStockQuantity(request.getStockQuantity());
        component.setCategory(category);

        return componentRepository.save(component);
    }

    @Transactional
    public void delete(Long id) {
        Component component = findById(id);
        if (buildItemRepository.existsByComponentId(id)) {
            throw new BusinessException("Componenta '" + component.getName() + "' este folosita intr-un build si nu poate fi stearsa.");
        }
        componentRepository.delete(component);
    }

    public ComponentRequest toRequest(Component component) {
        return ComponentRequest.builder()
                .name(component.getName())
                .brand(component.getBrand())
                .specs(component.getSpecs())
                .conditionType(component.getConditionType())
                .tdpWatts(component.getTdpWatts())
                .purchasePrice(component.getPurchasePrice())
                .stockQuantity(component.getStockQuantity())
                .categoryId(component.getCategory().getId())
                .build();
    }
}