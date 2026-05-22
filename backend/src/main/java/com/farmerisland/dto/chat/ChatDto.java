package com.farmerisland.dto.chat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatDto {
    private Long id;
    private Long consumerId;
    private String consumerName;
    private Long farmerId;
    private String farmerName;
    private LocalDateTime lastMessageAt;
    private LocalDateTime createdAt;
}
