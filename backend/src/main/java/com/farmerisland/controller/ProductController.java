package com.farmerisland.controller;

import com.farmerisland.dto.common.ApiResponse;
import com.farmerisland.dto.common.PageResponse;
import com.farmerisland.dto.product.ProductDetailDto;
import com.farmerisland.dto.product.ProductSummaryDto;
import com.farmerisland.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ApiResponse<PageResponse<ProductSummaryDto>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long farmerId,
            @RequestParam(required = false) BigDecimal minEco,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String sort) {
        return ApiResponse.ok(productService.search(search, categoryId, farmerId, minEco, featured, page, size, sort));
    }

    @GetMapping("/{slug}")
    public ApiResponse<ProductDetailDto> getBySlug(@PathVariable String slug) {
        return ApiResponse.ok(productService.getBySlug(slug));
    }
}
