package com.example.Food.Delivery.System.service;

import com.example.Food.Delivery.System.dto.DeliveryAssignmentResponseDto;
import com.example.Food.Delivery.System.entity.DeliveryAssignment;
import com.example.Food.Delivery.System.entity.DeliveryPartner;
import com.example.Food.Delivery.System.entity.Order;
import com.example.Food.Delivery.System.entity.Restaurant;
import com.example.Food.Delivery.System.enums.DeliveryAssignmentStatus;
import com.example.Food.Delivery.System.enums.DeliveryPartnerStatus;
import com.example.Food.Delivery.System.enums.OrderStatus;
import com.example.Food.Delivery.System.repository.DeliveryAssignmentRepository;
import com.example.Food.Delivery.System.repository.DeliveryPartnerRepository;
import com.example.Food.Delivery.System.repository.OrderRepository;
import com.example.Food.Delivery.System.repository.RestaurantRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeliveryAssignmentService {

    private final DeliveryAssignmentRepository deliveryAssignmentRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final OrderStateMachine orderStateMachine;

    @Value("${delivery.assignment.timeoutSeconds}")
    private long timeoutSeconds;

    @Transactional
    public void assignDeliveryPartner(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + orderId));

        List<DeliveryAssignment> pastAttempts = deliveryAssignmentRepository.findByOrderId(orderId);
        Set<Long> excludedPartnerIds = pastAttempts.stream()
                .filter(a -> a.getStatus() == DeliveryAssignmentStatus.REJECTED
                        || a.getStatus() == DeliveryAssignmentStatus.TIMED_OUT)
                .map(a -> a.getDeliveryPartner().getId())
                .collect(Collectors.toSet());

        List<DeliveryPartner> availablePartners = deliveryPartnerRepository.findByStatus(DeliveryPartnerStatus.AVAILABLE)
                .stream()
                .filter(p -> !excludedPartnerIds.contains(p.getId()))
                .toList();

        if (availablePartners.isEmpty()) {
            log.warn("No eligible delivery partners for order {}", orderId);
            return;
        }

        DeliveryPartner partner = availablePartners.get(0);
        partner.setStatus(DeliveryPartnerStatus.BUSY);
        deliveryPartnerRepository.save(partner);

        DeliveryAssignment assignment = DeliveryAssignment.builder()
                .order(order)
                .deliveryPartner(partner)
                .status(DeliveryAssignmentStatus.PENDING)
                .assignedAt(LocalDateTime.now())
                .timeoutAt(LocalDateTime.now().plusSeconds(timeoutSeconds))
                .build();

        deliveryAssignmentRepository.save(assignment);
        log.info("Assigned partner {} to order {}", partner.getId(), orderId);
    }

    @Transactional
    public DeliveryAssignmentResponseDto acceptAssignment(Long assignmentId, Long partnerUserId) {
        DeliveryAssignment assignment = getAssignmentAndVerifyPartner(assignmentId, partnerUserId);

        if (assignment.getStatus() != DeliveryAssignmentStatus.PENDING) {
            throw new IllegalStateException("This assignment is no longer pending");
        }
        if (LocalDateTime.now().isAfter(assignment.getTimeoutAt())) {
            throw new IllegalStateException("This assignment has already timed out");
        }

        assignment.setStatus(DeliveryAssignmentStatus.ACCEPTED);
        assignment.setRespondedAt(LocalDateTime.now());

        return mapToDto(deliveryAssignmentRepository.save(assignment));
    }

    @Transactional
    public DeliveryAssignmentResponseDto rejectAssignment(Long assignmentId, Long partnerUserId) {
        DeliveryAssignment assignment = getAssignmentAndVerifyPartner(assignmentId, partnerUserId);

        if (assignment.getStatus() != DeliveryAssignmentStatus.PENDING) {
            throw new IllegalStateException("This assignment is no longer pending");
        }

        assignment.setStatus(DeliveryAssignmentStatus.REJECTED);
        assignment.setRespondedAt(LocalDateTime.now());
        deliveryAssignmentRepository.save(assignment);

        freePartner(assignment.getDeliveryPartner());

        try {
            assignDeliveryPartner(assignment.getOrder().getId());
        } catch (Exception e) {
            log.warn("Reassignment after rejection failed for order {}: {}", assignment.getOrder().getId(), e.getMessage());
        }

        return mapToDto(assignment);
    }

    @Scheduled(fixedRateString = "${delivery.assignment.checkIntervalMs}")
    @Transactional
    public void processExpiredAssignments() {
        List<DeliveryAssignment> pendingAssignments = deliveryAssignmentRepository.findByStatus(DeliveryAssignmentStatus.PENDING);
        LocalDateTime now = LocalDateTime.now();

        for (DeliveryAssignment assignment : pendingAssignments) {
            if (now.isAfter(assignment.getTimeoutAt())) {
                log.info("Assignment {} timed out, reassigning", assignment.getId());

                assignment.setStatus(DeliveryAssignmentStatus.TIMED_OUT);
                deliveryAssignmentRepository.save(assignment);

                freePartner(assignment.getDeliveryPartner());

                try {
                    assignDeliveryPartner(assignment.getOrder().getId());
                } catch (Exception e) {
                    log.warn("Reassignment after timeout failed for order {}: {}", assignment.getOrder().getId(), e.getMessage());
                }
            }
        }
    }

    @Transactional
    public DeliveryAssignmentResponseDto markPickedUp(Long assignmentId, Long partnerUserId) {
        DeliveryAssignment assignment = getAssignmentAndVerifyPartner(assignmentId, partnerUserId);

        if (assignment.getStatus() != DeliveryAssignmentStatus.ACCEPTED) {
            throw new IllegalStateException("Assignment must be ACCEPTED before marking picked up");
        }

        Order order = assignment.getOrder();
        orderStateMachine.validateTransition(order.getStatus(), OrderStatus.OUT_FOR_DELIVERY);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        orderRepository.save(order);

        assignment.setStatus(DeliveryAssignmentStatus.PICKED_UP);
        return mapToDto(deliveryAssignmentRepository.save(assignment));
    }

    @Transactional
    public DeliveryAssignmentResponseDto markDelivered(Long assignmentId, Long partnerUserId) {
        DeliveryAssignment assignment = getAssignmentAndVerifyPartner(assignmentId, partnerUserId);

        if (assignment.getStatus() != DeliveryAssignmentStatus.PICKED_UP) {
            throw new IllegalStateException("Assignment must be PICKED_UP before marking delivered");
        }

        Order order = assignment.getOrder();
        orderStateMachine.validateTransition(order.getStatus(), OrderStatus.DELIVERED);
        order.setStatus(OrderStatus.DELIVERED);
        orderRepository.save(order);

        assignment.setStatus(DeliveryAssignmentStatus.DELIVERED);
        deliveryAssignmentRepository.save(assignment);

        freePartner(assignment.getDeliveryPartner());

        return mapToDto(assignment);
    }

    public List<DeliveryAssignmentResponseDto> getMyPendingAssignments(Long partnerUserId) {
        DeliveryPartner partner = deliveryPartnerRepository.findByUserId(partnerUserId)
                .orElseThrow(() -> new EntityNotFoundException("Delivery partner profile not found for this user"));

        List<DeliveryAssignment> assignments = deliveryAssignmentRepository
                .findByDeliveryPartnerIdAndStatus(partner.getId(), DeliveryAssignmentStatus.PENDING);

        return assignments.stream()
                .map(this::mapToDto)
                .toList();
    }

    private DeliveryAssignment getAssignmentAndVerifyPartner(Long assignmentId, Long partnerUserId) {
        DeliveryAssignment assignment = deliveryAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new EntityNotFoundException("Assignment not found with id: " + assignmentId));

        if (!assignment.getDeliveryPartner().getUser().getId().equals(partnerUserId)) {
            throw new AccessDeniedException("This assignment does not belong to you");
        }

        return assignment;
    }

    private void freePartner(DeliveryPartner partner) {
        partner.setStatus(DeliveryPartnerStatus.AVAILABLE);
        deliveryPartnerRepository.save(partner);
    }

    private DeliveryAssignmentResponseDto mapToDto(DeliveryAssignment assignment) {
        Order order = assignment.getOrder();

        Restaurant restaurant = restaurantRepository.findById(order.getRestaurantId()).orElse(null);

        return new DeliveryAssignmentResponseDto(
                assignment.getId(),
                order.getId(),
                order.getRestaurantId(),
                restaurant != null ? restaurant.getName() : "Unknown",
                restaurant != null ? restaurant.getAddress() : "Unknown",
                order.getUser().getName(),
                order.getDeliveryAddress(),
                order.getTotalAmount(),
                assignment.getStatus(),
                assignment.getAssignedAt(),
                assignment.getRespondedAt(),
                assignment.getTimeoutAt());
    }
}