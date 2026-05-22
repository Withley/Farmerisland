package com.farmerisland.dto.farmer;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FarmerUpdateRequest {
    private String farmName;
    private String description;
    private String location;
    private String region;
    private String coverImageUrl;
    private String ecoPractices;
    private BigDecimal sustainabilityScore;
}
