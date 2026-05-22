package com.farmerisland.controller;

import com.farmerisland.dto.admin.AdminAnalyticsDto;
import com.farmerisland.dto.common.ApiResponse;
import com.farmerisland.dto.common.PageResponse;
import com.farmerisland.dto.farmer.FarmerDto;
import com.farmerisland.dto.product.ProductDetailDto;
import com.farmerisland.dto.product.ProductSummaryDto;
import com.farmerisland.dto.user.UserDto;
import com.farmerisland.service.AdminService;
import com.farmerisland.service.FarmerService;
import com.farmerisland.service.ProductService;
import com.farmerisland.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final ProductService productService;
    private final FarmerService farmerService;

    @GetMapping("/analytics")
    public ApiResponse<AdminAnalyticsDto> analytics() {
        return ApiResponse.ok(adminService.getAnalytics());
    }

    @GetMapping("/users")
    public ApiResponse<PageResponse<UserDto>> users(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(userService.listUsers(search, page, size));
    }

    @PatchMapping("/users/{id}/suspend")
    public ApiResponse<UserDto> suspend(@PathVariable Long id, @RequestParam boolean value) {
        return ApiResponse.ok(userService.suspend(id, value));
    }

    @PatchMapping("/users/{id}/ban")
    public ApiResponse<UserDto> ban(@PathVariable Long id, @RequestParam boolean value) {
        return ApiResponse.ok(userService.ban(id, value));
    }

    @GetMapping("/products")
    public ApiResponse<List<ProductSummaryDto>> products() {
        return ApiResponse.ok(productService.getAllForAdmin());
    }

    @PatchMapping("/products/{id}/approve")
    public ApiResponse<ProductDetailDto> approveProduct(@PathVariable Long id) {
        return ApiResponse.ok(productService.approve(id));
    }

    @PatchMapping("/farmers/{id}/approve")
    public ApiResponse<FarmerDto> approveFarmer(@PathVariable Long id) {
        return ApiResponse.ok(farmerService.approve(id));
    }
}
