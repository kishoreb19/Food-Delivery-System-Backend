package com.example.Food.Delivery.System.service;

import com.example.Food.Delivery.System.dto.PaymentResponseDto;
import com.example.Food.Delivery.System.entity.Order;
import com.example.Food.Delivery.System.entity.Payment;
import com.example.Food.Delivery.System.enums.PaymentMethod;
import com.example.Food.Delivery.System.enums.PaymentStatus;
import com.example.Food.Delivery.System.repository.PaymentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public Payment recordSuccessfulPayment(Order order, PaymentMethod method) {
        Payment payment = Payment.builder()
                .order(order)
                .amount(order.getTotalAmount())
                .status(PaymentStatus.SUCCESS)
                .method(method)
                .build();
        return paymentRepository.save(payment);
    }

    public PaymentResponseDto getPaymentByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new EntityNotFoundException("No payment record found for order id: " + orderId));
        return mapToDto(payment);
    }

    private PaymentResponseDto mapToDto(Payment payment) {
        return new PaymentResponseDto(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getAmount(),
                payment.getStatus(),
                payment.getMethod(),
                payment.getCreatedAt());
    }
}