package com.farmerisland.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminAnalyticsDto {
    private long totalUsers;
    private long totalFarmers;
    private long totalProducts;
    private long pendingProductApprovals;
    private long totalOrders;
    private long pendingOrders;
    private long activeChats;
}
