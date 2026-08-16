package com.example.Food.Delivery.System.service;

import com.example.Food.Delivery.System.dto.*;
import com.example.Food.Delivery.System.entity.*;
import com.example.Food.Delivery.System.enums.OrderStatus;
import com.example.Food.Delivery.System.enums.PaymentStatus;
import com.example.Food.Delivery.System.enums.Role;
import com.example.Food.Delivery.System.repository.MenuItemRepository;
import com.example.Food.Delivery.System.repository.OrderRepository;
import com.example.Food.Delivery.System.repository.RestaurantRepository;
import com.example.Food.Delivery.System.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final OrderStateMachine orderStateMachine;
    private final DeliveryAssignmentService deliveryAssignmentService;
    private final PaymentService paymentService;

    @Transactional
    public OrderResponseDto placeOrder(Long userId, String idempotencyKey, PlaceOrderRequestDto request) {

        var existingOrder = orderRepository.findByIdempotencyKey(idempotencyKey);
        if (existingOrder.isPresent()) {
            return mapToResponseDto(existingOrder.get());
        }

        CartResponseDto cart = cartService.getCart(userId);
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot place an order with an empty cart");
        }

        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0.0;

        for (CartItem cartItem : cart.getItems()) {
            MenuItem menuItem = menuItemRepository.findById(cartItem.getMenuItemId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Menu item no longer exists: " + cartItem.getMenuItemId()));

            if (!menuItem.getAvailability()) {
                throw new IllegalArgumentException(
                        "Item '" + menuItem.getName() + "' is no longer available");
            }

            double subtotal = menuItem.getPrice() * cartItem.getQuantity();
            totalAmount += subtotal;

            orderItems.add(OrderItem.builder()
                    .menuItemId(menuItem.getId())
                    .itemName(menuItem.getName())
                    .itemPrice(menuItem.getPrice())
                    .quantity(cartItem.getQuantity())
                    .subtotal(subtotal)
                    .build());
        }

        // Payment check — failure stops everything here, order is never created, cart untouched
        if (request.getPaymentStatus() == PaymentStatus.FAILED) {
            throw new IllegalStateException("Payment failed. Order was not placed.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        Order order = Order.builder()
                .user(user)
                .restaurantId(cart.getRestaurantId())
                .status(OrderStatus.PLACED)
                .totalAmount(totalAmount)
                .idempotencyKey(idempotencyKey)
                .deliveryAddress(request.getDeliveryAddress())
                .build();

        for (OrderItem item : orderItems) {
            item.setOrder(order);
            order.getItems().add(item);
        }

        Order savedOrder = orderRepository.save(order);

        paymentService.recordSuccessfulPayment(savedOrder, request.getPaymentMethod());

        cartService.clearCart(userId);

        return mapToResponseDto(savedOrder);
    }

    public OrderResponseDto updateOrderStatus(Long orderId, OrderStatus newStatus, Long currentUserId, Role currentUserRole) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order with Id: " + orderId + " not found!"));
        Restaurant restaurant = restaurantRepository.findById(order.getRestaurantId())
                .orElseThrow(() -> new EntityNotFoundException("Restaurant with Id " + order.getRestaurantId() + " not found!"));

        OrderStatus currentOrderStatus = order.getStatus();
        // Check valid status change
        orderStateMachine.validateTransition(currentOrderStatus, newStatus);

        boolean isRestaurantOwner = currentUserRole.equals(Role.RESTAURANT_OWNER) && restaurant.getOwnerId().equals(currentUserId);
        boolean isAdmin = currentUserRole.equals(Role.ADMIN);
        boolean isCustomer = currentUserRole.equals(Role.CUSTOMER) && order.getUser().getId().equals(currentUserId);

        if (isRestaurantOwner || isAdmin) {
            if (newStatus != OrderStatus.ACCEPTED && newStatus != OrderStatus.PREPARING
                    && newStatus != OrderStatus.OUT_FOR_DELIVERY && newStatus != OrderStatus.CANCELLED) {
                throw new IllegalArgumentException("Restaurant owner cannot change status to " + newStatus);
            }

            order.setStatus(newStatus);
            Order savedOrder = orderRepository.save(order);

            // Trigger delivery assignment the moment the order is accepted.
            // Failure here must NOT roll back order acceptance — assignment can be retried/handled separately.
            if (newStatus == OrderStatus.ACCEPTED) {
                try {
                    deliveryAssignmentService.assignDeliveryPartner(savedOrder.getId());
                } catch (Exception e) {
                    log.warn("Delivery assignment failed for order {}: {}", savedOrder.getId(), e.getMessage());
                }
            }

            return mapToResponseDto(savedOrder);
        }

        if (isCustomer) {
            if (newStatus != OrderStatus.CANCELLED) {
                throw new IllegalArgumentException("Customer cannot change status to " + newStatus);
            }
            order.setStatus(newStatus);
            return mapToResponseDto(orderRepository.save(order));
        }

        throw new AccessDeniedException("You do not have permission to update this order's status");
    }

    public OrderResponseDto getOrderById(Long orderId, Long currentUserId, Role currentUserRole){
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new EntityNotFoundException("Order with Id: "+orderId+" does not exists!"));
        Restaurant restaurant = restaurantRepository.findById(order.getRestaurantId()).orElseThrow(() -> new EntityNotFoundException("Restaurant with Id: "+order.getRestaurantId()+" does not exists!"));

        boolean isRestaurantOwner = currentUserRole.equals(Role.RESTAURANT_OWNER) && restaurant.getOwnerId().equals(currentUserId);
        boolean isCustomer = currentUserRole.equals(Role.CUSTOMER) && order.getUser().getId().equals(currentUserId);
        boolean isAdmin = currentUserRole.equals(Role.ADMIN);

        if(!isRestaurantOwner && !isCustomer && !isAdmin){
            throw new AccessDeniedException("You don't have access to this Order "+orderId);
        }

        return mapToResponseDto(order);
    }

    public List<OrderResponseDto> getOrdersByUser(Long targetUserId, Long currentUserId, Role currentUserRole, OrderStatus status) {
        boolean isSelf = targetUserId.equals(currentUserId);
        boolean isAdmin = currentUserRole.equals(Role.ADMIN);

        if (!isSelf && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to view this user's orders");
        }

        List<Order> orders = (status == null)
                ? orderRepository.findByUserIdOrderByCreatedAtDesc(targetUserId)
                : orderRepository.findByUserIdAndStatusOrderByCreatedAtDesc(targetUserId, status);

        return orders.stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    public List<OrderResponseDto> getOrdersByRestaurant(String restaurantId, Long currentUserId, Role currentUserRole, OrderStatus status) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new EntityNotFoundException("Restaurant with Id: " + restaurantId + " does not exist!"));

        boolean isOwner = restaurant.getOwnerId().equals(currentUserId);
        boolean isAdmin = currentUserRole.equals(Role.ADMIN);

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You do not have permission to view orders for this restaurant");
        }

        List<Order> orders = (status == null)
                ? orderRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId)
                : orderRepository.findByRestaurantIdAndStatusOrderByCreatedAtDesc(restaurantId, status);

        return orders.stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    private OrderResponseDto mapToResponseDto(Order order) {
        List<OrderItemResponseDto> itemDtos = order.getItems().stream()
                .map(item -> new OrderItemResponseDto(
                        item.getMenuItemId(),
                        item.getItemName(),
                        item.getItemPrice(),
                        item.getQuantity(),
                        item.getSubtotal()))
                .toList();

        OrderUserSummaryDto userSummary = new OrderUserSummaryDto(
                order.getUser().getId(),
                order.getUser().getName(),
                order.getUser().getEmail());

        return new OrderResponseDto(
                order.getId(),
                userSummary,
                order.getRestaurantId(),
                order.getStatus(),
                order.getTotalAmount(),
                itemDtos,
                order.getCreatedAt());
    }
}