package com.farmerisland.service;

import com.farmerisland.domain.enums.OrderStatus;
import com.farmerisland.dto.admin.AdminAnalyticsDto;
import com.farmerisland.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final FarmerRepository farmerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final ChatRepository chatRepository;

    public AdminAnalyticsDto getAnalytics() {
        return AdminAnalyticsDto.builder()
                .totalUsers(userRepository.count())
                .totalFarmers(farmerRepository.count())
                .totalProducts(productRepository.count())
                .pendingProductApprovals(productRepository.countByApprovedFalse())
                .totalOrders(orderRepository.count())
                .pendingOrders(orderRepository.countByStatus(OrderStatus.PENDING))
                .activeChats(chatRepository.count())
                .build();
    }
}
