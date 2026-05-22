package com.farmerisland.controller;

import com.farmerisland.dto.auth.AuthRequest;
import com.farmerisland.dto.auth.AuthResponse;
import com.farmerisland.dto.auth.RegisterRequest;
import com.farmerisland.dto.common.ApiResponse;
import com.farmerisland.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.register(request));
    }
}
