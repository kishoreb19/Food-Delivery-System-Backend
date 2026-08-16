package com.example.Food.Delivery.System.entity;

import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Cart implements Serializable {
    private Long userId;
    private String restaurantId;
    private List<CartItem> items;
}