package com.example.Food.Delivery.System.service;

import com.example.Food.Delivery.System.dto.AdminStatsResponseDto;
import com.example.Food.Delivery.System.dto.OrderResponseDto;
import com.example.Food.Delivery.System.dto.UserResponseDto;
import com.example.Food.Delivery.System.entity.Order;
import com.example.Food.Delivery.System.entity.User;
import com.example.Food.Delivery.System.enums.OrderStatus;
import com.example.Food.Delivery.System.enums.Role;
import com.example.Food.Delivery.System.repository.OrderRepository;
import com.example.Food.Delivery.System.repository.RestaurantRepository;
import com.example.Food.Delivery.System.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final ModelMapper modelMapper;

    public Page<OrderResponseDto> getAllOrders(OrderStatus status, Pageable pageable) {
        Page<Order> orders = (status == null)
                ? orderRepository.findAll(pageable)
                : orderRepository.findByStatus(status, pageable);

        return orders.map(this::mapOrderToDto);
    }

    public List<UserResponseDto> getAllUsers(Role role) {
        List<User> users = (role == null)
                ? userRepository.findAll()
                : userRepository.findByRole(role);

        return users.stream()
                .map(user -> modelMapper.map(user, UserResponseDto.class))
                .toList();
    }

    public AdminStatsResponseDto getStats() {
        Map<OrderStatus, Long> ordersByStatus = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            ordersByStatus.put(status, orderRepository.countByStatus(status));
        }

        Double totalRevenue = orderRepository.sumRevenueByStatus(OrderStatus.DELIVERED);
        long totalOrders = orderRepository.count();
        long totalUsers = userRepository.count();
        long totalRestaurants = restaurantRepository.count();

        return new AdminStatsResponseDto(ordersByStatus, totalRevenue, totalOrders, totalUsers, totalRestaurants);
    }

    private OrderResponseDto mapOrderToDto(Order order) {
        // Reuses the same mapping shape as OrderService.mapToResponseDto —
        // duplicated here since that method is private to OrderService.
        // Consider extracting to a shared mapper/component if this duplication bothers you.
        List<com.example.Food.Delivery.System.dto.OrderItemResponseDto> itemDtos = order.getItems().stream()
                .map(item -> new com.example.Food.Delivery.System.dto.OrderItemResponseDto(
                        item.getMenuItemId(), item.getItemName(), item.getItemPrice(),
                        item.getQuantity(), item.getSubtotal()))
                .toList();

        com.example.Food.Delivery.System.dto.OrderUserSummaryDto userSummary =
                new com.example.Food.Delivery.System.dto.OrderUserSummaryDto(
                        order.getUser().getId(), order.getUser().getName(), order.getUser().getEmail());

        return new OrderResponseDto(
                order.getId(), userSummary, order.getRestaurantId(), order.getStatus(),
                order.getTotalAmount(), itemDtos, order.getCreatedAt());
    }
}