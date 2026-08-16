package com.example.Food.Delivery.System.controller;

import com.example.Food.Delivery.System.dto.DeliveryPartnerResponseDto;
import com.example.Food.Delivery.System.dto.UpdateDeliveryPartnerStatusDto;
import com.example.Food.Delivery.System.entity.User;
import com.example.Food.Delivery.System.service.DeliveryPartnerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/delivery-partners")
@RequiredArgsConstructor
public class DeliveryPartnerController {

    private final DeliveryPartnerService deliveryPartnerService;

    @PostMapping("/register")
    @PreAuthorize("hasRole('DELIVERY_PARTNER')")
    public ResponseEntity<DeliveryPartnerResponseDto> register(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(deliveryPartnerService.registerAsPartner(currentUser.getId()));
    }

    @PatchMapping("/status")
    @PreAuthorize("hasRole('DELIVERY_PARTNER')")
    public ResponseEntity<DeliveryPartnerResponseDto> updateStatus(
            @Valid @RequestBody UpdateDeliveryPartnerStatusDto request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(deliveryPartnerService.updateStatus(currentUser.getId(), request.getStatus()));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DELIVERY_PARTNER')")
    public ResponseEntity<DeliveryPartnerResponseDto> getMyProfile(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(deliveryPartnerService.getMyProfile(currentUser.getId()));
    }
}