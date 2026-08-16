package com.example.Food.Delivery.System.repository;

import com.example.Food.Delivery.System.entity.Order;
import com.example.Food.Delivery.System.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByIdempotencyKey(String idempotencyKey);
    List<Order> findByUserId(Long userId);
    List<Order> findByRestaurantId(String restaurantId);

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Order> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, OrderStatus status);

    List<Order> findByRestaurantIdOrderByCreatedAtDesc(String restaurantId);
    List<Order> findByRestaurantIdAndStatusOrderByCreatedAtDesc(String restaurantId, OrderStatus status);

    Page<Order> findAll(Pageable pageable); // already inherited from JpaRepository, listed for clarity
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
    long countByStatus(OrderStatus status);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status = :status")
    Double sumRevenueByStatus(@Param("status") OrderStatus status);
}