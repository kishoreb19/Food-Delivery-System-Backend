package com.example.Food.Delivery.System.dto;

import com.example.Food.Delivery.System.entity.CartItem;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter @Setter @AllArgsConstructor
public class CartResponseDto {
    private Long userId;
    private String restaurantId;
    private List<CartItem> items;
    private Double totalAmount;
}