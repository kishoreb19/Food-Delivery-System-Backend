package com.example.Food.Delivery.System.dto;

import com.example.Food.Delivery.System.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter @Setter @AllArgsConstructor
public class AdminStatsResponseDto {
    private Map<OrderStatus, Long> ordersByStatus;
    private Double totalRevenue;
    private Long totalOrders;
    private Long totalUsers;
    private Long totalRestaurants;
}