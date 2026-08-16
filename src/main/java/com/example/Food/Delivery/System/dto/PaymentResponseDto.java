package com.example.Food.Delivery.System.dto;

import com.example.Food.Delivery.System.enums.PaymentMethod;
import com.example.Food.Delivery.System.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter @AllArgsConstructor
public class PaymentResponseDto {
    private Long id;
    private Long orderId;
    private Double amount;
    private PaymentStatus status;
    private PaymentMethod method;
    private LocalDateTime createdAt;
}