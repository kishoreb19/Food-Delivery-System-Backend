package com.example.Food.Delivery.System.dto;

import com.example.Food.Delivery.System.enums.OrderStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class UpdateOrderStatusDto {
    @NotNull
    private OrderStatus newStatus;
}