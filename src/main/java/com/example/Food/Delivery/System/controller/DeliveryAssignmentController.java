package com.example.Food.Delivery.System.controller;

import com.example.Food.Delivery.System.dto.DeliveryAssignmentResponseDto;
import com.example.Food.Delivery.System.entity.User;
import com.example.Food.Delivery.System.service.DeliveryAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/delivery-assignments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DELIVERY_PARTNER')")
public class DeliveryAssignmentController {

    private final DeliveryAssignmentService deliveryAssignmentService;

    @PatchMapping("/{assignmentId}/accept")
    public ResponseEntity<DeliveryAssignmentResponseDto> accept(
            @PathVariable Long assignmentId, @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(deliveryAssignmentService.acceptAssignment(assignmentId, currentUser.getId()));
    }

    @PatchMapping("/{assignmentId}/reject")
    public ResponseEntity<DeliveryAssignmentResponseDto> reject(
            @PathVariable Long assignmentId, @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(deliveryAssignmentService.rejectAssignment(assignmentId, currentUser.getId()));
    }

    @PatchMapping("/{assignmentId}/picked-up")
    public ResponseEntity<DeliveryAssignmentResponseDto> pickedUp(
            @PathVariable Long assignmentId, @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(deliveryAssignmentService.markPickedUp(assignmentId, currentUser.getId()));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<DeliveryAssignmentResponseDto>> getMyPendingAssignments(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(deliveryAssignmentService.getMyPendingAssignments(currentUser.getId()));
    }

    @PatchMapping("/{assignmentId}/delivered")
    public ResponseEntity<DeliveryAssignmentResponseDto> delivered(
            @PathVariable Long assignmentId, @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(deliveryAssignmentService.markDelivered(assignmentId, currentUser.getId()));
    }
}