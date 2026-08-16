package com.example.Food.Delivery.System.service;

import com.example.Food.Delivery.System.dto.DeliveryPartnerResponseDto;
import com.example.Food.Delivery.System.entity.DeliveryPartner;
import com.example.Food.Delivery.System.entity.User;
import com.example.Food.Delivery.System.enums.DeliveryPartnerStatus;
import com.example.Food.Delivery.System.enums.Role;
import com.example.Food.Delivery.System.repository.DeliveryPartnerRepository;
import com.example.Food.Delivery.System.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeliveryPartnerService {

    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final UserRepository userRepository;

    public DeliveryPartnerResponseDto registerAsPartner(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        if (user.getRole() != Role.DELIVERY_PARTNER) {
            throw new IllegalArgumentException("Only users with role DELIVERY_PARTNER can register as a delivery partner");
        }

        if (deliveryPartnerRepository.findByUserId(userId).isPresent()) {
            throw new IllegalArgumentException("This user is already registered as a delivery partner");
        }

        DeliveryPartner partner = DeliveryPartner.builder()
                .user(user)
                .status(DeliveryPartnerStatus.OFFLINE)
                .build();

        return mapToDto(deliveryPartnerRepository.save(partner));
    }

    public DeliveryPartnerResponseDto updateStatus(Long userId, DeliveryPartnerStatus newStatus) {
        if (newStatus == DeliveryPartnerStatus.BUSY) {
            throw new IllegalArgumentException("BUSY is set automatically by the system and cannot be set manually");
        }

        DeliveryPartner partner = deliveryPartnerRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Delivery partner profile not found for this user"));

        partner.setStatus(newStatus);
        return mapToDto(deliveryPartnerRepository.save(partner));
    }

    public DeliveryPartnerResponseDto getMyProfile(Long userId) {
        DeliveryPartner partner = deliveryPartnerRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Delivery partner profile not found for this user"));
        return mapToDto(partner);
    }

    private DeliveryPartnerResponseDto mapToDto(DeliveryPartner partner) {
        return new DeliveryPartnerResponseDto(
                partner.getId(),
                partner.getUser().getId(),
                partner.getUser().getName(),
                partner.getStatus());
    }
}