package com.farmerisland.controller;

import com.farmerisland.dto.chat.ChatDto;
import com.farmerisland.dto.chat.MessageDto;
import com.farmerisland.dto.chat.SendMessageRequest;
import com.farmerisland.dto.common.ApiResponse;
import com.farmerisland.security.SecurityUtils;
import com.farmerisland.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chats")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping
    public ApiResponse<List<ChatDto>> list() {
        return ApiResponse.ok(chatService.getUserChats(SecurityUtils.currentUserId()));
    }

    @GetMapping("/{chatId}/messages")
    public ApiResponse<List<MessageDto>> messages(@PathVariable Long chatId) {
        return ApiResponse.ok(chatService.getMessages(SecurityUtils.currentUserId(), chatId));
    }

    @PostMapping("/messages")
    public ApiResponse<MessageDto> send(@Valid @RequestBody SendMessageRequest request) {
        return ApiResponse.ok(chatService.sendMessage(SecurityUtils.currentUserId(), request));
    }
}
