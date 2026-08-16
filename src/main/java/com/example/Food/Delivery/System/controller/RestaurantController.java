package com.example.Food.Delivery.System.controller;

import com.example.Food.Delivery.System.dto.CreateRestaurantRequestDto;
import com.example.Food.Delivery.System.dto.RestaurantResponseDto;
import com.example.Food.Delivery.System.entity.User;
import com.example.Food.Delivery.System.enums.FoodType;
import com.example.Food.Delivery.System.enums.Role;
import com.example.Food.Delivery.System.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/restaurants")
@RequiredArgsConstructor
public class RestaurantController {
    private final RestaurantService restaurantService;

    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<RestaurantResponseDto> createRestaurant(
            @Valid @RequestBody CreateRestaurantRequestDto request,
            @AuthenticationPrincipal User currentUser) {

        RestaurantResponseDto response = restaurantService.createRestaurant(currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<RestaurantResponseDto>> getAllRestaurants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, sortBy));
        return ResponseEntity.ok(restaurantService.getAllRestaurants(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponseDto> getRestaurantById(String id){
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    @GetMapping("/owner")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<List<RestaurantResponseDto>> getRestaurantByOwnerId(
            @RequestParam(required = false) Long id,
            @AuthenticationPrincipal User currentUser){

        Long ownerId;

        if(currentUser.getRole().equals(Role.ADMIN)){
            if(id == null){
                throw new IllegalArgumentException("Admin must provide an owner id via ?id=");
            }
            ownerId = id;
        }else{
            ownerId = currentUser.getId();
        }
        return ResponseEntity.ok(restaurantService.getRestaurantByOwnerId(ownerId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<RestaurantResponseDto> updateRestaurant(
            @PathVariable String id,
            @Valid @RequestBody CreateRestaurantRequestDto request,
            @AuthenticationPrincipal User currentUser) {

        RestaurantResponseDto response = restaurantService.updateRestaurant(
                id, request, currentUser.getId(), currentUser.getRole());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<Void> deleteRestaurant(
            @PathVariable String id,
            @AuthenticationPrincipal User currentUser) {

        restaurantService.deleteRestaurant(id, currentUser.getId(), currentUser.getRole());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<RestaurantResponseDto>> searchRestaurants(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) List<String> cuisine,
            @RequestParam(required = false) FoodType foodType,
            @RequestParam(required = false) Double minRating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(restaurantService.searchRestaurants(name, cuisine, foodType, minRating, pageable));
    }

}
