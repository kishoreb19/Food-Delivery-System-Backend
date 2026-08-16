package com.example.Food.Delivery.System.dto;

import com.example.Food.Delivery.System.enums.FoodType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.time.LocalTime;
import java.util.List;

@Getter@Setter
public class RestaurantResponseDto {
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
