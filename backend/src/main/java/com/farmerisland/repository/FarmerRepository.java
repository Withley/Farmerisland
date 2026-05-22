package com.farmerisland.repository;

import com.farmerisland.domain.entity.Farmer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FarmerRepository extends JpaRepository<Farmer, Long> {
    Optional<Farmer> findBySlug(String slug);
    Optional<Farmer> findByUserId(Long userId);

    @Query("SELECT f FROM Farmer f WHERE f.approved = true AND " +
           "(:search IS NULL OR LOWER(f.farmName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(f.location) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Farmer> searchApproved(@Param("search") String search, Pageable pageable);
}
