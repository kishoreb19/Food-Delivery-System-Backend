package com.example.Food.Delivery.System.repository;

import com.example.Food.Delivery.System.entity.DeliveryAssignment;
import com.example.Food.Delivery.System.enums.DeliveryAssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface DeliveryAssignmentRepository extends JpaRepository<DeliveryAssignment, Long> {
    List<DeliveryAssignment> findByOrderId(Long orderId);
    List<DeliveryAssignment> findByDeliveryPartnerIdAndStatus(Long deliveryPartnerId, DeliveryAssignmentStatus status);
    List<DeliveryAssignment> findByStatus(DeliveryAssignmentStatus status);
}
