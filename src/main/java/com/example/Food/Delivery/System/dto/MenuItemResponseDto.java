package com.example.Food.Delivery.System.dto;

import com.example.Food.Delivery.System.enums.FoodType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MenuItemResponseDto {
    private String id;
    private String restaurantId;
    private String name;
    private String description;
    private Double price;
    private String category;
    private FoodType foodType;
    private Boolean availability;
}