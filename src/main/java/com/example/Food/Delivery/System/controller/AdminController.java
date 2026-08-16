package com.example.Food.Delivery.System.controller;

import com.example.Food.Delivery.System.dto.AdminStatsResponseDto;
import com.example.Food.Delivery.System.dto.OrderResponseDto;
import com.example.Food.Delivery.System.dto.UserResponseDto;
import com.example.Food.Delivery.System.enums.OrderStatus;
import com.example.Food.Delivery.System.enums.Role;
import com.example.Food.Delivery.System.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/orders")
    public ResponseEntity<Page<OrderResponseDto>> getAllOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(adminService.getAllOrders(status, pageable));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDto>> getAllUsers(
            @RequestParam(required = false) Role role) {
        return ResponseEntity.ok(adminService.getAllUsers(role));
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsResponseDto> getStats() {
        return ResponseEntity.ok(adminService.getStats());
    }
}