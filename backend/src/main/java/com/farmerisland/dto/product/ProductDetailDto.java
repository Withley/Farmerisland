package com.farmerisland.dto.product;

import com.farmerisland.dto.category.CategoryDto;
import com.farmerisland.dto.farmer.FarmerDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDetailDto {
    private Long id;
    private String slug;
    private String nameEn;
    private String nameAz;
    private String nameRu;
    private String descriptionEn;
    private String descriptionAz;
    private String descriptionRu;
    private BigDecimal price;
    private String currency;
    private Integer stockQuantity;
    private String unit;
    private BigDecimal ecoScore;
    private String productionMethod;
    private String chemicalUsageInfo;
    private String sustainabilityInfo;
    private String packagingType;
    private String farmOrigin;
    private LocalDate harvestDate;
    private String ecologyNotes;
    private Boolean active;
    private Boolean approved;
    private Boolean featured;
    private FarmerDto farmer;
    private CategoryDto category;
    private List<ProductImageDto> images;
}
