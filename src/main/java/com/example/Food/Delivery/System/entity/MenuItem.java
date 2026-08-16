package com.example.Food.Delivery.System.entity;

import com.example.Food.Delivery.System.enums.FoodType;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "menu_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MenuItem {
    @Id
    private String id;
    private String restaurantId;
    private String name;
    private String description;
    private Double price;
    private String category;
    private FoodType foodType;
    private Boolean availability;
}
