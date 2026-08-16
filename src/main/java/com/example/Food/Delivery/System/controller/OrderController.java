package com.example.Food.Delivery.System.controller;

import com.example.Food.Delivery.System.dto.OrderResponseDto;
import com.example.Food.Delivery.System.dto.PaymentResponseDto;
import com.example.Food.Delivery.System.dto.PlaceOrderRequestDto;
import com.example.Food.Delivery.System.dto.UpdateOrderStatusDto;
import com.example.Food.Delivery.System.entity.User;
import com.example.Food.Delivery.System.enums.OrderStatus;
import com.example.Food.Delivery.System.service.OrderService;
import com.example.Food.Delivery.System.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<OrderResponseDto> placeOrder(
            @Valid @RequestBody PlaceOrderRequestDto request,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @AuthenticationPrincipal User currentUser) {

        OrderResponseDto response = orderService.placeOrder(currentUser.getId(), idempotencyKey, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponseDto> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusDto request,
            @AuthenticationPrincipal User currentUser) {

        OrderResponseDto response = orderService.updateOrderStatus(
                orderId, request.getNewStatus(), currentUser.getId(), currentUser.getRole());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{orderId}/payment")
    public ResponseEntity<PaymentResponseDto> getPayment(
            @PathVariable Long orderId,
            @AuthenticationPrincipal User currentUser) {
        orderService.getOrderById(orderId, currentUser.getId(), currentUser.getRole()); // reuse ownership check
        return ResponseEntity.ok(paymentService.getPaymentByOrderId(orderId));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseDto> getOrderById(
            @PathVariable Long orderId,
            @AuthenticationPrincipal User currentUser) {

        return ResponseEntity.ok(orderService.getOrderById(orderId, currentUser.getId(), currentUser.getRole()));
    }

    @GetMapping("/my")
    public ResponseEntity<List<OrderResponseDto>> getMyOrders(
            @RequestParam(required = false) OrderStatus status,
            @AuthenticationPrincipal User currentUser) {

        List<OrderResponseDto> orders = orderService.getOrdersByUser(
                currentUser.getId(), currentUser.getId(), currentUser.getRole(), status);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderResponseDto>> getOrdersForUser(
            @PathVariable Long userId,
            @RequestParam(required = false) OrderStatus status,
            @AuthenticationPrincipal User currentUser) {

        List<OrderResponseDto> orders = orderService.getOrdersByUser(
                userId, currentUser.getId(), currentUser.getRole(), status);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<List<OrderResponseDto>> getOrdersByRestaurant(
            @PathVariable String restaurantId,
            @RequestParam(required = false) OrderStatus status,
            @AuthenticationPrincipal User currentUser) {

        List<OrderResponseDto> orders = orderService.getOrdersByRestaurant(
                restaurantId, currentUser.getId(), currentUser.getRole(), status);
        return ResponseEntity.ok(orders);
    }
}