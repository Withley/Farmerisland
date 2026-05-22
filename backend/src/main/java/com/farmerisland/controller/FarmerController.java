package com.farmerisland.controller;

import com.farmerisland.dto.common.ApiResponse;
import com.farmerisland.dto.common.PageResponse;
import com.farmerisland.dto.order.OrderDto;
import com.farmerisland.dto.farmer.FarmerDto;
import com.farmerisland.dto.farmer.FarmerUpdateRequest;
import com.farmerisland.dto.product.ProductRequest;
import com.farmerisland.dto.product.ProductDetailDto;
import com.farmerisland.dto.product.ProductSummaryDto;
import com.farmerisland.service.OrderService;
import com.farmerisland.repository.FarmerRepository;
import com.farmerisland.security.SecurityUtils;
import com.farmerisland.service.FarmerService;
import com.farmerisland.service.ProductService;
import com.farmerisland.exception.ApiException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class FarmerController {

    private final FarmerService farmerService;
    private final ProductService productService;
    private final OrderService orderService;
    private final FarmerRepository farmerRepository;

    @GetMapping("/farmers")
    public ApiResponse<PageResponse<FarmerDto>> list(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.ok(farmerService.list(search, page, size));
    }

    @GetMapping("/farmers/{slug}")
    public ApiResponse<FarmerDto> getBySlug(@PathVariable String slug) {
        return ApiResponse.ok(farmerService.getBySlug(slug));
    }

    @GetMapping("/farmer/profile")
    public ApiResponse<FarmerDto> myProfile() {
        Long userId = SecurityUtils.currentUserId();
        return ApiResponse.ok(farmerService.getBySlug(
                farmerRepository.findByUserId(userId)
                        .orElseThrow(() -> new ApiException("Farmer not found", HttpStatus.NOT_FOUND))
                        .getSlug()));
    }

    @PutMapping("/farmer/profile")
    public ApiResponse<FarmerDto> updateProfile(@Valid @RequestBody FarmerUpdateRequest request) {
        return ApiResponse.ok(farmerService.updateProfile(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/farmer/products")
    public ApiResponse<PageResponse<ProductSummaryDto>> myProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long farmerId = getFarmerId();
        return ApiResponse.ok(productService.getFarmerProducts(farmerId, page, size));
    }

    @PostMapping("/farmer/products")
    public ApiResponse<ProductDetailDto> createProduct(@Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok(productService.create(getFarmerId(), request));
    }

    @PutMapping("/farmer/products/{id}")
    public ApiResponse<ProductDetailDto> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok(productService.update(getFarmerId(), id, request));
    }

    @DeleteMapping("/farmer/products/{id}")
    public ApiResponse<Void> deleteProduct(@PathVariable Long id) {
        productService.delete(getFarmerId(), id);
        return ApiResponse.okMessage("Product deleted");
    }

    @GetMapping("/farmer/orders")
    public ApiResponse<PageResponse<OrderDto>> farmerOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(orderService.getFarmerOrders(getFarmerId(), page, size));
    }

    private Long getFarmerId() {
        return farmerRepository.findByUserId(SecurityUtils.currentUserId())
                .orElseThrow(() -> new ApiException("Farmer profile not found", HttpStatus.NOT_FOUND))
                .getId();
    }
}
