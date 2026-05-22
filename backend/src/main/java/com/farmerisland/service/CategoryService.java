package com.farmerisland.service;

import com.farmerisland.dto.category.CategoryDto;
import com.farmerisland.mapper.EntityMapper;
import com.farmerisland.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final EntityMapper mapper;

    public List<CategoryDto> getAll() {
        return categoryRepository.findAll().stream()
                .sorted((a, b) -> Integer.compare(
                        a.getSortOrder() != null ? a.getSortOrder() : 0,
                        b.getSortOrder() != null ? b.getSortOrder() : 0))
                .map(mapper::toCategoryDto)
                .toList();
    }
}
