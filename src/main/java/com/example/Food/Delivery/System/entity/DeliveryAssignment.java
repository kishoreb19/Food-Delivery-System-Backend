package com.example.Food.Delivery.System.entity;

import com.example.Food.Delivery.System.enums.DeliveryAssignmentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_assignments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeliveryAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //"one order can have multiple DeliveryAssignment rows over its lifetime" (the history/audit trail for reassignment)
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne
    @JoinColumn(name = "delivery_partner_id", nullable = false)
    private DeliveryPartner deliveryPartner;

    @Enumerated(EnumType.STRING)
    private DeliveryAssignmentStatus status;

    private LocalDateTime assignedAt;
    private LocalDateTime respondedAt;
    private LocalDateTime timeoutAt;

    @Version
    private Long version;
}