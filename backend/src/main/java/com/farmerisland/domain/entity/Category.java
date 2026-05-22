package com.farmerisland.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(name = "name_az")
    private String nameAz;

    @Column(name = "name_ru")
    private String nameRu;

    @Column(nullable = false, unique = true)
    private String slug;

    private String icon;

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;
}
