package com.example.Food.Delivery.System.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class OrderItemResponseDto {
    private String menuItemId;
    private String itemName;
    private Double itemPrice;
    private Integer quantity;
    private Double subtotal;
}