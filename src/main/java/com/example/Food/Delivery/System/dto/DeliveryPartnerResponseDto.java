package com.example.Food.Delivery.System.dto;

import com.example.Food.Delivery.System.enums.DeliveryPartnerStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter @AllArgsConstructor
public class DeliveryPartnerResponseDto {
    private Long id;
    private Long userId;
    private String name;
    private DeliveryPartnerStatus status;
}