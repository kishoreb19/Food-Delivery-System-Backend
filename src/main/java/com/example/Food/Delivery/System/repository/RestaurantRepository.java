package com.example.Food.Delivery.System.repository;

import com.example.Food.Delivery.System.entity.Restaurant;
import com.example.Food.Delivery.System.enums.FoodType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface RestaurantRepository extends MongoRepository<Restaurant, String> {
    List<Restaurant> findByOwnerId(Long ownerId);
    List<Restaurant> findByCuisinesIn(List<String> cuisines);
    List<Restaurant> findByNameContainingIgnoreCase(String name);
    List<Restaurant> findByFoodType(FoodType foodType);
}
