package com.example.Food.Delivery.System.entity;

import com.example.Food.Delivery.System.enums.FoodType;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalTime;
import java.util.List;

@Document(collection = "restaurants")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Restaurant {
    @Id
    private String id;
    private String name;
    private List<String> cuisines;
    private String address;
    private Double rating;
    private Long ownerId;
    private FoodType foodType;
    private LocalTime openTime;
    private LocalTime closeTime;
}
