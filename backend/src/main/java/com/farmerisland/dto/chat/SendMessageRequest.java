package com.farmerisland.dto.chat;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SendMessageRequest {
    private Long chatId;
    private Long farmerId;
    @NotBlank
    private String content;
}
