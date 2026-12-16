package com.rigcraft.service;

import com.rigcraft.dto.BuildMetrics;
import com.rigcraft.dto.PcBuildRequest;
import com.rigcraft.entity.*;
import com.rigcraft.exception.BusinessException;
import com.rigcraft.exception.ResourceNotFoundException;
import com.rigcraft.repository.ComponentRepository;
import com.rigcraft.repository.PcBuildRepository;
import com.rigcraft.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PcBuildService {

    private final PcBuildRepository pcBuildRepository;
    private final ComponentRepository componentRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<PcBuild> findAll() {
        return pcBuildRepository.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public PcBuild findById(Long id) {
        return pcBuildRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sistemul PC cu ID " + id + " nu exista."));
    }

    @Transactional(readOnly = true)
    public List<PcBuild> filter(String keyword, BuildStatus status, TargetUse targetUse) {
        return pcBuildRepository.findAllWithDetails().stream()
                .filter(b -> keyword == null || keyword.isBlank()
                        || b.getBuildName().toLowerCase().contains(keyword.trim().toLowerCase()))
                .filter(b -> status == null || b.getStatus() == status)
                .filter(b -> targetUse == null || b.getTargetUse() == targetUse)
                .toList();
    }

    @Transactional
    public PcBuild create(PcBuildRequest request, String username) {
        User creator = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizatorul '" + username + "' nu exista."));

        PcBuild build = PcBuild.builder()
                .buildName(request.getBuildName().trim())
                .targetUse(request.getTargetUse())
                .salePrice(request.getSalePrice())
                .status(request.getStatus())
                .createdBy(creator)
                .build();

        return pcBuildRepository.save(build);
    }

    @Transactional
    public PcBuild update(Long id, PcBuildRequest request) {
        PcBuild build = findById(id);
        build.setBuildName(request.getBuildName().trim());
        build.setTargetUse(request.getTargetUse());
        build.setSalePrice(request.getSalePrice());
        build.setStatus(request.getStatus());
        return pcBuildRepository.save(build);
    }

    @Transactional
    public void delete(Long id) {
        PcBuild build = findById(id);
        if (build.getStatus() != BuildStatus.SOLD) {
            for (BuildItem item : build.getItems()) {
                Component component = item.getComponent();
                component.setStockQuantity(component.getStockQuantity() + item.getQuantity());
                componentRepository.save(component);
            }
        }
        pcBuildRepository.delete(build);
    }

    @Transactional
    public PcBuild addItem(Long buildId, Long componentId, int quantity) {
        if (quantity < 1) {
            throw new BusinessException("Cantitatea trebuie sa fie cel putin 1.");
        }

        PcBuild build = findById(buildId);
        Component component = componentRepository.findByIdWithCategory(componentId)
                .orElseThrow(() -> new ResourceNotFoundException("Componenta cu ID " + componentId + " nu exista."));

        if (component.getStockQuantity() < quantity) {
            throw new BusinessException("Stoc insuficient pentru '" + component.getName()
                    + "'. Disponibil: " + component.getStockQuantity());
        }

        component.setStockQuantity(component.getStockQuantity() - quantity);
        componentRepository.save(component);

        Optional<BuildItem> existingItem = build.getItems().stream()
                .filter(i -> i.getComponent().getId().equals(componentId))
                .findFirst();

        if (existingItem.isPresent()) {
            BuildItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            BuildItem newItem = BuildItem.builder()
                    .pcBuild(build)
                    .component(component)
                    .quantity(quantity)
                    .build();
            build.getItems().add(newItem);
        }

        return pcBuildRepository.save(build);
    }

    @Transactional
    public PcBuild removeItem(Long buildId, Long itemId) {
        PcBuild build = findById(buildId);
        BuildItem item = build.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Piesa nu a fost gasita in acest sistem."));

        Component component = item.getComponent();
        component.setStockQuantity(component.getStockQuantity() + item.getQuantity());
        componentRepository.save(component);

        build.getItems().remove(item);
        return pcBuildRepository.save(build);
    }

    public BuildMetrics calculateMetrics(PcBuild build) {
        BigDecimal totalCost = build.getItems().stream()
                .map(i -> i.getComponent().getPurchasePrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal salePrice = build.getSalePrice() != null ? build.getSalePrice() : BigDecimal.ZERO;
        BigDecimal profit = salePrice.subtract(totalCost).setScale(2, RoundingMode.HALF_UP);

        BigDecimal marginPercent = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (salePrice.compareTo(BigDecimal.ZERO) > 0) {
            marginPercent = profit.multiply(BigDecimal.valueOf(100))
                    .divide(salePrice, 2, RoundingMode.HALF_UP);
        }

        int totalTdp = build.getItems().stream()
                .mapToInt(i -> i.getComponent().getTdpWatts() * i.getQuantity())
                .sum();

        int recommendedPsu = 0;
        if (totalTdp > 0) {
            int rawPsu = (int) Math.ceil((totalTdp * 1.35 + 50.0) / 50.0) * 50;
            recommendedPsu = Math.max(450, rawPsu);
        }

        return new BuildMetrics(totalCost, profit, marginPercent, totalTdp, recommendedPsu);
    }

    public PcBuildRequest toRequest(PcBuild build) {
        return PcBuildRequest.builder()
                .buildName(build.getBuildName())
                .targetUse(build.getTargetUse())
                .salePrice(build.getSalePrice())
                .status(build.getStatus())
                .build();
    }
}