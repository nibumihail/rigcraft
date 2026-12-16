package com.rigcraft.repository;

import com.rigcraft.entity.BuildItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BuildItemRepository extends JpaRepository<BuildItem, Long> {
    List<BuildItem> findByPcBuildId(Long pcBuildId);
    Optional<BuildItem> findByPcBuildIdAndComponentId(Long pcBuildId, Long componentId);
    boolean existsByComponentId(Long componentId);
}