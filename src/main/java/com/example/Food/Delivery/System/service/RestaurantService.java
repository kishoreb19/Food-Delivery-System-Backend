package com.example.Food.Delivery.System.service;

import com.example.Food.Delivery.System.dto.CreateRestaurantRequestDto;
import com.example.Food.Delivery.System.dto.RestaurantResponseDto;
import com.example.Food.Delivery.System.entity.Restaurant;
import com.example.Food.Delivery.System.enums.FoodType;
import com.example.Food.Delivery.System.enums.Role;
import com.example.Food.Delivery.System.repository.RestaurantRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final ModelMapper modelMapper;
    private final MongoTemplate mongoTemplate;

    public RestaurantResponseDto createRestaurant(Long ownerId, CreateRestaurantRequestDto createRestaurantDto){
        Restaurant restaurant = modelMapper.map(createRestaurantDto, Restaurant.class);
        restaurant.setOwnerId(ownerId);
        restaurant.setRating(0.0);
        return modelMapper.map(restaurantRepository.save(restaurant), RestaurantResponseDto.class);
    }

    // RestaurantService
    public List<RestaurantResponseDto> getAllRestaurants(Pageable pageable) {
        return restaurantRepository.findAll(pageable)
                .map(restaurant -> modelMapper.map(restaurant, RestaurantResponseDto.class))
                .getContent();
    }

    public RestaurantResponseDto getRestaurantById(String id){
        Restaurant restaurant = restaurantRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Restaurant with Id: "+ id + " not found."));
        return modelMapper.map(restaurant, RestaurantResponseDto.class);
    }

    public List<RestaurantResponseDto> getRestaurantByOwnerId(Long id){
        List<Restaurant> restaurantList = restaurantRepository.findByOwnerId(id);

        return restaurantList.stream()
                .map(restaurant -> modelMapper.map(restaurant, RestaurantResponseDto.class))
                .toList();
    }

    public RestaurantResponseDto updateRestaurant(String id, CreateRestaurantRequestDto request, Long currentUserId, Role currentUserRole) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant with Id: " + id + " not found."));

        boolean isOwner = restaurant.getOwnerId().equals(currentUserId);
        boolean isAdmin = currentUserRole == Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to update this restaurant");
        }

        restaurant.setName(request.getName());
        restaurant.setCuisines(request.getCuisines());
        restaurant.setAddress(request.getAddress());
        restaurant.setFoodType(request.getFoodType());
        restaurant.setOpenTime(request.getOpenTime());
        restaurant.setCloseTime(request.getCloseTime());

        return modelMapper.map(restaurantRepository.save(restaurant), RestaurantResponseDto.class);
    }

    public void deleteRestaurant(String id, Long currentUserId, Role currentUserRole) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant with Id: " + id + " not found."));

        boolean isOwner = restaurant.getOwnerId().equals(currentUserId);
        boolean isAdmin = currentUserRole == Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to delete this restaurant");
        }

        restaurantRepository.deleteById(id);
    }

    public List<RestaurantResponseDto> searchRestaurants(
            String name, List<String> cuisines, FoodType foodType, Double minRating, Pageable pageable) {

        Query query = new Query();
        List<Criteria> criteriaList = new ArrayList<>();

        if (name != null && !name.isBlank()) {
            criteriaList.add(Criteria.where("name").regex(name, "i"));
        }
        if (cuisines != null && !cuisines.isEmpty()) {
            criteriaList.add(Criteria.where("cuisines").in(cuisines));
        }
        if (foodType != null) {
            criteriaList.add(Criteria.where("foodType").is(foodType));
        }
        if (minRating != null) {
            if ((minRating < 0 || minRating > 5)) {
                throw new IllegalArgumentException("minRating must be between 0 and 5");
            }
            criteriaList.add(Criteria.where("rating").gte(minRating));
        }

        if (!criteriaList.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(criteriaList.toArray(new Criteria[0])));
        }

        long total = mongoTemplate.count(query, Restaurant.class);
        query.with(pageable);

        List<RestaurantResponseDto> results = mongoTemplate.find(query, Restaurant.class).stream()
                .map(r -> modelMapper.map(r, RestaurantResponseDto.class))
                .toList();

        //return new PageImpl<>(results, pageable, total);
        return results;
    }
}