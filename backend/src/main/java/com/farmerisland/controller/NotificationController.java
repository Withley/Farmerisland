package com.farmerisland.controller;

import com.farmerisland.dto.common.ApiResponse;
import com.farmerisland.dto.notification.NotificationDto;
import com.farmerisland.security.SecurityUtils;
import com.farmerisland.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ApiResponse<List<NotificationDto>> list() {
        return ApiResponse.ok(notificationService.getForUser(SecurityUtils.currentUserId()));
    }

    @PatchMapping("/{id}/read")
    public ApiResponse<NotificationDto> markRead(@PathVariable Long id) {
        return ApiResponse.ok(notificationService.markRead(SecurityUtils.currentUserId(), id));
    }
}
