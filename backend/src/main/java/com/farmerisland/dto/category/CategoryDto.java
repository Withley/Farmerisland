package com.farmerisland.dto.category;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDto {
    private Long id;
    private String nameEn;
    private String nameAz;
    private String nameRu;
    private String slug;
    private String icon;
    private Integer sortOrder;
}
