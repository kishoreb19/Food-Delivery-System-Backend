package com.example.Food.Delivery.System.service;

import com.example.Food.Delivery.System.dto.AddCartItemRequestDto;
import com.example.Food.Delivery.System.dto.CartResponseDto;
import com.example.Food.Delivery.System.entity.Cart;
import com.example.Food.Delivery.System.entity.CartItem;
import com.example.Food.Delivery.System.entity.MenuItem;
import com.example.Food.Delivery.System.repository.MenuItemRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class CartService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final MenuItemRepository menuItemRepository;

//    private static final long CART_TTL_MINUTES = 30;
    @Value("${cart.ttlMinutes}")
    private long cartTtlMinutes;

    private String getCartKey(Long userId) {
        return "cart:" + userId;
    }

    public CartResponseDto addItemToCart(Long userId, AddCartItemRequestDto request) {
        MenuItem menuItem = menuItemRepository.findById(request.getMenuItemId())
                .orElseThrow(() -> new EntityNotFoundException("MenuItem not found with id: " + request.getMenuItemId()));

        if (!menuItem.getAvailability()) {
            throw new IllegalArgumentException("This item is currently unavailable");
        }

        String key = getCartKey(userId);
        Cart cart = (Cart) redisTemplate.opsForValue().get(key);

        if (cart == null) {
            cart = Cart.builder()
                    .userId(userId)
                    .restaurantId(menuItem.getRestaurantId())
                    .items(new ArrayList<>())
                    .build();
        } else if (!cart.getRestaurantId().equals(menuItem.getRestaurantId())) {
            throw new IllegalArgumentException(
                    "Your cart contains items from a different restaurant. Clear your cart to add items from this restaurant.");
        }

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getMenuItemId().equals(menuItem.getId()))
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + request.getQuantity());
        } else {
            cart.getItems().add(CartItem.builder()
                    .menuItemId(menuItem.getId())
                    .name(menuItem.getName())
                    .price(menuItem.getPrice())
                    .quantity(request.getQuantity())
                    .build());
        }

        redisTemplate.opsForValue().set(key, cart, cartTtlMinutes, TimeUnit.MINUTES);
        return mapToDto(cart);
    }

    public CartResponseDto updateItemQuantity(Long userId, String menuItemId, Integer quantity) {
        String key = getCartKey(userId);
        Cart cart = (Cart) redisTemplate.opsForValue().get(key);

        if (cart == null) {
            throw new EntityNotFoundException("Cart is empty");
        }

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getMenuItemId().equals(menuItemId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Item not found in cart"));

        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            item.setQuantity(quantity);
        }

        if (cart.getItems().isEmpty()) {
            redisTemplate.delete(key);
            return mapToDto(cart);
        }

        redisTemplate.opsForValue().set(key, cart, cartTtlMinutes, TimeUnit.MINUTES);
        return mapToDto(cart);
    }

    public void removeItem(Long userId, String menuItemId) {
        String key = getCartKey(userId);
        Cart cart = (Cart) redisTemplate.opsForValue().get(key);

        if (cart == null) {
            throw new EntityNotFoundException("Cart is empty");
        }

        cart.getItems().removeIf(item -> item.getMenuItemId().equals(menuItemId));

        if (cart.getItems().isEmpty()) {
            redisTemplate.delete(key);
        } else {
            redisTemplate.opsForValue().set(key, cart, cartTtlMinutes, TimeUnit.MINUTES);
        }
    }

    public CartResponseDto getCart(Long userId) {
        Cart cart = (Cart) redisTemplate.opsForValue().get(getCartKey(userId));
        if (cart == null) {
            cart = Cart.builder().userId(userId).restaurantId(null).items(new ArrayList<>()).build();
        }
        return mapToDto(cart);
    }

    public void clearCart(Long userId) {
        redisTemplate.delete(getCartKey(userId));
    }

    private CartResponseDto mapToDto(Cart cart) {
        double total = cart.getItems().stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
        return new CartResponseDto(cart.getUserId(), cart.getRestaurantId(), cart.getItems(), total);
    }
}