package com.farmerisland.service;

import com.farmerisland.domain.entity.Chat;
import com.farmerisland.domain.entity.Farmer;
import com.farmerisland.domain.entity.Message;
import com.farmerisland.domain.entity.User;
import com.farmerisland.dto.chat.ChatDto;
import com.farmerisland.dto.chat.MessageDto;
import com.farmerisland.dto.chat.SendMessageRequest;
import com.farmerisland.exception.ApiException;
import com.farmerisland.mapper.EntityMapper;
import com.farmerisland.repository.ChatRepository;
import com.farmerisland.repository.FarmerRepository;
import com.farmerisland.repository.MessageRepository;
import com.farmerisland.repository.NotificationRepository;
import com.farmerisland.repository.UserRepository;
import com.farmerisland.domain.entity.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final FarmerRepository farmerRepository;
    private final NotificationRepository notificationRepository;
    private final EntityMapper mapper;
    private final SimpMessagingTemplate messagingTemplate;

    public List<ChatDto> getUserChats(Long userId) {
        return chatRepository.findByParticipant(userId).stream()
                .map(mapper::toChatDto)
                .toList();
    }

    public List<MessageDto> getMessages(Long userId, Long chatId) {
        Chat chat = getChatForUser(userId, chatId);
        return messageRepository.findByChatIdOrderByCreatedAtAsc(chat.getId()).stream()
                .map(mapper::toMessageDto)
                .toList();
    }

    @Transactional
    public MessageDto sendMessage(Long senderId, SendMessageRequest request) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        Chat chat;
        if (request.getChatId() != null) {
            chat = getChatForUser(senderId, request.getChatId());
        } else if (request.getFarmerId() != null) {
            Farmer farmer = farmerRepository.findById(request.getFarmerId())
                    .orElseThrow(() -> new ApiException("Farmer not found", HttpStatus.NOT_FOUND));
            chat = chatRepository.findByConsumerIdAndFarmerId(senderId, farmer.getId())
                    .orElseGet(() -> chatRepository.save(Chat.builder()
                            .consumer(sender)
                            .farmer(farmer)
                            .build()));
        } else {
            throw new ApiException("chatId or farmerId required", HttpStatus.BAD_REQUEST);
        }

        Message message = Message.builder()
                .chat(chat)
                .sender(sender)
                .content(request.getContent())
                .build();
        message = messageRepository.save(message);

        chat.setLastMessageAt(LocalDateTime.now());
        chatRepository.save(chat);

        MessageDto dto = mapper.toMessageDto(message);
        messagingTemplate.convertAndSend("/topic/chat/" + chat.getId(), dto);

        User recipient = chat.getConsumer().getId().equals(senderId)
                ? chat.getFarmer().getUser()
                : chat.getConsumer();

        if (!recipient.getId().equals(senderId)) {
            notificationRepository.save(Notification.builder()
                    .user(recipient)
                    .title("New Message")
                    .message(sender.getFirstName() + " sent you a message")
                    .type("CHAT")
                    .link("/chat?chatId=" + chat.getId())
                    .build());
            messagingTemplate.convertAndSend("/topic/notifications/" + recipient.getId(), dto);
        }

        return dto;
    }

    private Chat getChatForUser(Long userId, Long chatId) {
        Chat chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ApiException("Chat not found", HttpStatus.NOT_FOUND));
        boolean isParticipant = chat.getConsumer().getId().equals(userId)
                || chat.getFarmer().getUser().getId().equals(userId);
        if (!isParticipant) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        return chat;
    }
}
