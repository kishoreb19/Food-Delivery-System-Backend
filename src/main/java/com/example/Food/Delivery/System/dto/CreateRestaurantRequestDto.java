package com.example.Food.Delivery.System.dto;

import com.example.Food.Delivery.System.enums.FoodType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
import java.util.List;

@Getter @Setter
public class CreateRestaurantRequestDto {
    @NotBlank
    private String name;

    @NotEmpty
    private List<String> cuisines;

    @NotBlank
    private String address;

    @NotNull
    private FoodType foodType;

    @NotNull
    private LocalTime openTime;

    @NotNull
    private LocalTime closeTime;
}
