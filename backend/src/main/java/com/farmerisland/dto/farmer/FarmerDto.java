package com.farmerisland.dto.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FarmerDto {
    private Long id;
    private Long userId;
    private String farmName;
    private String slug;
    private String description;
    private String location;
    private String region;
    private Boolean certified;
    private Boolean approved;
    private String coverImageUrl;
    private String ecoPractices;
    private BigDecimal sustainabilityScore;
    private String ownerName;
}
