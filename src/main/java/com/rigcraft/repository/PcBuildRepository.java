package com.rigcraft.repository;

import com.rigcraft.entity.BuildStatus;
import com.rigcraft.entity.PcBuild;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PcBuildRepository extends JpaRepository<PcBuild, Long> {

    @Query("SELECT DISTINCT b FROM PcBuild b " +
            "LEFT JOIN FETCH b.createdBy " +
            "LEFT JOIN FETCH b.items i " +
            "LEFT JOIN FETCH i.component c " +
            "LEFT JOIN FETCH c.category " +
            "ORDER BY b.createdAt DESC")
    List<PcBuild> findAllWithDetails();

    @Query("SELECT b FROM PcBuild b " +
            "LEFT JOIN FETCH b.createdBy " +
            "LEFT JOIN FETCH b.items i " +
            "LEFT JOIN FETCH i.component c " +
            "LEFT JOIN FETCH c.category " +
            "WHERE b.id = :id")
    Optional<PcBuild> findByIdWithDetails(@Param("id") Long id);

    List<PcBuild> findByStatus(BuildStatus status);
}