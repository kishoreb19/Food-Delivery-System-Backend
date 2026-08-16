package com.example.Food.Delivery.System.service;

import com.example.Food.Delivery.System.dto.CreateMenuItemRequestDto;
import com.example.Food.Delivery.System.dto.MenuItemResponseDto;
import com.example.Food.Delivery.System.entity.MenuItem;
import com.example.Food.Delivery.System.entity.Restaurant;
import com.example.Food.Delivery.System.enums.Role;
import com.example.Food.Delivery.System.repository.MenuItemRepository;
import com.example.Food.Delivery.System.repository.RestaurantRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuItemService {
    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final ModelMapper modelMapper;

    public MenuItemResponseDto createMenuItem(String restaurantId, CreateMenuItemRequestDto request, Long currentUserId, Role currentUserRole) {
        getRestaurantAndVerifyOwnership(restaurantId, currentUserId, currentUserRole);

        MenuItem menuItem = modelMapper.map(request, MenuItem.class);
        menuItem.setRestaurantId(restaurantId);

        return modelMapper.map(menuItemRepository.save(menuItem), MenuItemResponseDto.class);
    }

    public MenuItemResponseDto updateMenuItem(String restaurantId, String itemId, CreateMenuItemRequestDto request, Long currentUserId, Role currentUserRole) {
        MenuItem menuItem = getMenuItemBelongingToRestaurant(restaurantId, itemId);
        getRestaurantAndVerifyOwnership(restaurantId, currentUserId, currentUserRole);

        menuItem.setName(request.getName());
        menuItem.setCategory(request.getCategory());
        menuItem.setAvailability(request.getAvailability());
        menuItem.setFoodType(request.getFoodType());
        menuItem.setPrice(request.getPrice());
        menuItem.setDescription(request.getDescription());

        return modelMapper.map(menuItemRepository.save(menuItem), MenuItemResponseDto.class);
    }

    public void deleteMenuItem(String restaurantId, String itemId, Long currentUserId, Role currentUserRole) {
        MenuItem menuItem = getMenuItemBelongingToRestaurant(restaurantId, itemId);
        getRestaurantAndVerifyOwnership(restaurantId, currentUserId, currentUserRole);

        menuItemRepository.delete(menuItem);
    }

    public boolean toggleAvailability(String restaurantId, String itemId, Long currentUserId, Role currentUserRole) {
        MenuItem menuItem = getMenuItemBelongingToRestaurant(restaurantId, itemId);
        getRestaurantAndVerifyOwnership(restaurantId, currentUserId, currentUserRole);

        menuItem.setAvailability(!menuItem.getAvailability());

        return menuItemRepository.save(menuItem).getAvailability();
    }

    public List<MenuItemResponseDto> getMenuByRestaurantId(String restaurantId) {
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant with Id: " + restaurantId + " not found."));

        List<MenuItem> menuItems = menuItemRepository.findByRestaurantId(restaurantId);

        return menuItems.stream()
                .map(menuItem -> modelMapper.map(menuItem, MenuItemResponseDto.class))
                .collect(Collectors.toList());
    }

    private Restaurant getRestaurantAndVerifyOwnership(String restaurantId, Long currentUserId, Role currentUserRole) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant with Id: " + restaurantId + " not found."));

        boolean isOwner = restaurant.getOwnerId().equals(currentUserId);
        boolean isAdmin = currentUserRole.equals(Role.ADMIN);

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to modify this restaurant's menu");
        }

        return restaurant;
    }

    private MenuItem getMenuItemBelongingToRestaurant(String restaurantId, String itemId) {
        MenuItem menuItem = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("MenuItem with Id: " + itemId + " not found."));

        if (!menuItem.getRestaurantId().equals(restaurantId)) {
            throw new IllegalArgumentException("This item " + itemId + " does not belong to restaurant " + restaurantId);
        }

        return menuItem;
    }
}