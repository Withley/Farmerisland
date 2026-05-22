package com.farmerisland.repository;

import com.farmerisland.domain.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySlug(String slug);

    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.images LEFT JOIN FETCH p.farmer f LEFT JOIN FETCH p.category WHERE p.slug = :slug")
    Optional<Product> findBySlugWithDetails(@Param("slug") String slug);

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.approved = true AND " +
           "(:search IS NULL OR LOWER(p.nameEn) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(p.nameAz) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(p.nameRu) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
           "(:farmerId IS NULL OR p.farmer.id = :farmerId) AND " +
           "(:minEco IS NULL OR p.ecoScore >= :minEco) AND " +
           "(:featured IS NULL OR p.featured = :featured)")
    Page<Product> searchPublic(
            @Param("search") String search,
            @Param("categoryId") Long categoryId,
            @Param("farmerId") Long farmerId,
            @Param("minEco") BigDecimal minEco,
            @Param("featured") Boolean featured,
            Pageable pageable);

    Page<Product> findByFarmerId(Long farmerId, Pageable pageable);

    long countByApprovedFalse();
}
