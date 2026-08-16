package com.example.Food.Delivery.System.repository;

import com.example.Food.Delivery.System.entity.DeliveryPartner;
import com.example.Food.Delivery.System.enums.DeliveryPartnerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner, Long> {
    List<DeliveryPartner> findByStatus(DeliveryPartnerStatus status);
    Optional<DeliveryPartner> findByUserId(Long userId);
}
