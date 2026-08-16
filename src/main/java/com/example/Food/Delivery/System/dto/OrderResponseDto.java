package com.example.Food.Delivery.System.dto;

import com.example.Food.Delivery.System.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OrderResponseDto {
    private Long id;
    private OrderUserSummaryDto user;
    private String restaurantId;
    private OrderStatus status;
    private Double totalAmount;
    private List<OrderItemResponseDto> items;
    private LocalDateTime createdAt;
}