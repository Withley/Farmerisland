package com.farmerisland.dto.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSummaryDto {
    private Long id;
    private String slug;
    private String nameEn;
    private String nameAz;
    private String nameRu;
    private BigDecimal price;
    private String currency;
    private BigDecimal ecoScore;
    private Integer stockQuantity;
    private String unit;
    private Boolean featured;
    private String primaryImageUrl;
    private Long farmerId;
    private String farmerName;
    private String farmerSlug;
    private Long categoryId;
    private String categorySlug;
}
