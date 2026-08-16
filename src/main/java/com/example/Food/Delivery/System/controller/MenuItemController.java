package com.example.Food.Delivery.System.controller;

import com.example.Food.Delivery.System.dto.CreateMenuItemRequestDto;
import com.example.Food.Delivery.System.dto.MenuItemResponseDto;
import com.example.Food.Delivery.System.entity.User;
import com.example.Food.Delivery.System.enums.Role;
import com.example.Food.Delivery.System.service.MenuItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/restaurants")
public class MenuItemController {

    private final MenuItemService menuItemService;

    @PostMapping("/{restaurantId}/menu-items")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<MenuItemResponseDto> createMenuItem(@PathVariable String restaurantId,
                                                              @Valid @RequestBody CreateMenuItemRequestDto request,
                                                              @AuthenticationPrincipal User currentUser){
        return ResponseEntity.status(HttpStatus.CREATED).body(menuItemService.createMenuItem(restaurantId,request,currentUser.getId(),currentUser.getRole()));
    }

    @PutMapping("/{restaurantId}/menu-items/{itemId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<MenuItemResponseDto> updateMenuItem(@PathVariable String restaurantId,
                                                              @PathVariable String itemId,
                                                              @Valid @RequestBody CreateMenuItemRequestDto request,
                                                              @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.OK).body(menuItemService.updateMenuItem(restaurantId, itemId,request, currentUser.getId(), currentUser.getRole()));
    }

    @DeleteMapping("/{restaurantId}/menu-items/{itemId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable String restaurantId,
                                                 @PathVariable String itemId,
                                                 @AuthenticationPrincipal User currentUser){
        menuItemService.deleteMenuItem(restaurantId,itemId, currentUser.getId(), currentUser.getRole());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{restaurantId}/menu-items/{itemId}/availability")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<Boolean> toggleAvailability(@PathVariable String restaurantId,
                                                      @PathVariable String itemId,
                                                      @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(menuItemService.toggleAvailability(restaurantId, itemId, currentUser.getId(), currentUser.getRole()));
    }

    @GetMapping("/{restaurantId}/menu-items")
    public ResponseEntity<List<MenuItemResponseDto>> getMenuByRestaurantId(@PathVariable String restaurantId){
        return ResponseEntity.ok(menuItemService.getMenuByRestaurantId(restaurantId));
    }
}
