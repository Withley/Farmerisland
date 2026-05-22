package com.farmerisland.controller;

import com.farmerisland.dto.cart.CartItemDto;
import com.farmerisland.dto.cart.CartUpdateRequest;
import com.farmerisland.dto.common.ApiResponse;
import com.farmerisland.security.SecurityUtils;
import com.farmerisland.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ApiResponse<List<CartItemDto>> getCart() {
        return ApiResponse.ok(cartService.getCart(SecurityUtils.currentUserId()));
    }

    @PostMapping
    public ApiResponse<List<CartItemDto>> update(@Valid @RequestBody CartUpdateRequest request) {
        return ApiResponse.ok(cartService.addOrUpdate(SecurityUtils.currentUserId(), request));
    }

    @DeleteMapping("/{productId}")
    public ApiResponse<Void> remove(@PathVariable Long productId) {
        cartService.remove(SecurityUtils.currentUserId(), productId);
        return ApiResponse.okMessage("Removed from cart");
    }

    @DeleteMapping
    public ApiResponse<Void> clear() {
        cartService.clear(SecurityUtils.currentUserId());
        return ApiResponse.okMessage("Cart cleared");
    }
}
