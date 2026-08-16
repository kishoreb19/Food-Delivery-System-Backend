package com.example.Food.Delivery.System.dto;

import com.example.Food.Delivery.System.enums.PaymentMethod;
import com.example.Food.Delivery.System.enums.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class PlaceOrderRequestDto {
    @NotBlank
    private String deliveryAddress;

    @NotNull
    private PaymentMethod paymentMethod;

    @NotNull
    private PaymentStatus paymentStatus;
}