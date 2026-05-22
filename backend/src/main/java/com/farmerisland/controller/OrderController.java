package com.farmerisland.controller;

import com.farmerisland.domain.enums.OrderStatus;
import com.farmerisland.dto.common.ApiResponse;
import com.farmerisland.dto.common.PageResponse;
import com.farmerisland.dto.order.CheckoutRequest;
import com.farmerisland.dto.order.OrderDto;
import com.farmerisland.security.SecurityUtils;
import com.farmerisland.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ApiResponse<OrderDto> checkout(@Valid @RequestBody CheckoutRequest request) {
        return ApiResponse.ok(orderService.checkout(SecurityUtils.currentUserId(), request));
    }

    @GetMapping
    public ApiResponse<PageResponse<OrderDto>> myOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(orderService.getUserOrders(SecurityUtils.currentUserId(), page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDto> getOrder(@PathVariable Long id) {
        return ApiResponse.ok(orderService.getOrder(SecurityUtils.currentUserId(), id));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<OrderDto> updateStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        return ApiResponse.ok(orderService.updateStatus(id, status));
    }
}
