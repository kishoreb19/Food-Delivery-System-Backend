package com.example.Food.Delivery.System.controller;

import com.example.Food.Delivery.System.dto.AddCartItemRequestDto;
import com.example.Food.Delivery.System.dto.CartResponseDto;
import com.example.Food.Delivery.System.entity.User;
import com.example.Food.Delivery.System.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    public ResponseEntity<CartResponseDto> addItem(
            @Valid @RequestBody AddCartItemRequestDto request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(cartService.addItemToCart(currentUser.getId(), request));
    }

    @PutMapping("/items/{menuItemId}")
    public ResponseEntity<CartResponseDto> updateItemQuantity(
            @PathVariable String menuItemId,
            @RequestParam Integer quantity,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(cartService.updateItemQuantity(currentUser.getId(), menuItemId, quantity));
    }

    @DeleteMapping("/items/{menuItemId}")
    public ResponseEntity<Void> removeItem(
            @PathVariable String menuItemId,
            @AuthenticationPrincipal User currentUser) {
        cartService.removeItem(currentUser.getId(), menuItemId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<CartResponseDto> getCart(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(cartService.getCart(currentUser.getId()));
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal User currentUser) {
        cartService.clearCart(currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}