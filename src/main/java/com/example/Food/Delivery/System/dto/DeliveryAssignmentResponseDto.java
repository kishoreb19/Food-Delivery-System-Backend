package com.example.Food.Delivery.System.dto;

import com.example.Food.Delivery.System.enums.DeliveryAssignmentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter @AllArgsConstructor
public class DeliveryAssignmentResponseDto {
    private Long id;
    private Long orderId;
    private String restaurantId;
    private String restaurantName;
    private String restaurantAddress;
    private String customerName;
    private String deliveryAddress;
    private Double orderTotal;
    private DeliveryAssignmentStatus status;
    private LocalDateTime assignedAt;
    private LocalDateTime respondedAt;
    private LocalDateTime timeoutAt;
}