package com.farmerisland.dto.product;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProductRequest {
    @NotBlank
    private String nameEn;
    private String nameAz;
    private String nameRu;
    private String descriptionEn;
    private String descriptionAz;
    private String descriptionRu;

    @NotNull @DecimalMin("0.01")
    private BigDecimal price;

    private String currency = "AZN";

    @NotNull @Min(0)
    private Integer stockQuantity;

    private String unit = "kg";
    private Long categoryId;

    @DecimalMin("0") @DecimalMax("100")
    private BigDecimal ecoScore;

    private String productionMethod;
    private String chemicalUsageInfo;
    private String sustainabilityInfo;
    private String packagingType;
    private String farmOrigin;
    private LocalDate harvestDate;
    private String ecologyNotes;
    private Boolean active = true;
    private Boolean featured = false;
    private String primaryImageUrl;
}
