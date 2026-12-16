package com.rigcraft.repository;

import com.rigcraft.entity.Component;
import com.rigcraft.entity.ConditionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ComponentRepository extends JpaRepository<Component, Long> {

    @Query("SELECT c FROM Component c JOIN FETCH c.category ORDER BY c.category.name, c.name")
    List<Component> findAllWithCategory();

    @Query("SELECT c FROM Component c JOIN FETCH c.category WHERE c.id = :id")
    Optional<Component> findByIdWithCategory(@Param("id") Long id);

    @Query("SELECT c FROM Component c JOIN FETCH c.category WHERE c.category.id = :categoryId ORDER BY c.name")
    List<Component> findByCategoryId(@Param("categoryId") Long categoryId);

    List<Component> findByConditionType(ConditionType conditionType);

    @Query("SELECT c FROM Component c JOIN FETCH c.category " +
            "WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.brand) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.specs) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Component> searchByKeyword(@Param("keyword") String keyword);
}