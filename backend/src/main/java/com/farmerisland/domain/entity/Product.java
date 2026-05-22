package com.farmerisland.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    private Farmer farmer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "name_az")
    private String nameAz;

    @Column(name = "name_ru")
    private String nameRu;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(name = "description_en", columnDefinition = "TEXT")
    private String descriptionEn;

    @Column(name = "description_az", columnDefinition = "TEXT")
    private String descriptionAz;

    @Column(name = "description_ru", columnDefinition = "TEXT")
    private String descriptionRu;

    @Column(nullable = false)
    private BigDecimal price;

    @Builder.Default
    private String currency = "AZN";

    @Column(name = "stock_quantity")
    @Builder.Default
    private Integer stockQuantity = 0;

    @Builder.Default
    private String unit = "kg";

    @Column(name = "eco_score")
    @Builder.Default
    private BigDecimal ecoScore = BigDecimal.ZERO;

    @Column(name = "production_method")
    private String productionMethod;

    @Column(name = "chemical_usage_info", columnDefinition = "TEXT")
    private String chemicalUsageInfo;

    @Column(name = "sustainability_info", columnDefinition = "TEXT")
    private String sustainabilityInfo;

    @Column(name = "packaging_type")
    private String packagingType;

    @Column(name = "farm_origin")
    private String farmOrigin;

    @Column(name = "harvest_date")
    private LocalDate harvestDate;

    @Column(name = "ecology_notes", columnDefinition = "TEXT")
    private String ecologyNotes;

    @Builder.Default
    private Boolean active = true;

    @Builder.Default
    private Boolean approved = false;

    @Builder.Default
    private Boolean featured = false;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    @Builder.Default
    private List<EcoReport> ecoReports = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
