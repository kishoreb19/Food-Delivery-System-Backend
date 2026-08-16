package com.example.Food.Delivery.System.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class AddCartItemRequestDto {
    @NotBlank
    private String menuItemId;

    @NotNull
    @Positive
    private Integer quantity;
}