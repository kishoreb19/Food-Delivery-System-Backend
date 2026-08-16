package com.example.Food.Delivery.System.entity;

import lombok.*;

import java.io.Serializable;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CartItem implements Serializable {
    private String menuItemId;
    private String name;
    private Double price;
    private Integer quantity;
}