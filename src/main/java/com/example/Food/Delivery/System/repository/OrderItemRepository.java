package com.example.Food.Delivery.System.repository;

import com.example.Food.Delivery.System.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}