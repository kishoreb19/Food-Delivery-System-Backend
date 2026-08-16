package com.example.Food.Delivery.System.service;

import com.example.Food.Delivery.System.enums.OrderStatus;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class OrderStateMachine {

    //PLACED           --> ACCEPTED, CANCELLED
    //ACCEPTED         --> PREPARING, CANCELLED
    //PREPARING        --> OUT_FOR_DELIVERY
    //OUT_FOR_DELIVERY --> DELIVERED
    //DELIVERED        --> (terminal, nothing)
    //CANCELLED        --> (terminal, nothing)

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS =
            Map.of(
            OrderStatus.PLACED, Set.of(OrderStatus.ACCEPTED, OrderStatus.CANCELLED),
            OrderStatus.ACCEPTED, Set.of(OrderStatus.PREPARING, OrderStatus.CANCELLED),
            OrderStatus.PREPARING, Set.of(OrderStatus.OUT_FOR_DELIVERY),
            OrderStatus.OUT_FOR_DELIVERY, Set.of(OrderStatus.DELIVERED),
            OrderStatus.DELIVERED, Set.of(),
            OrderStatus.CANCELLED, Set.of()
            );

    public boolean validateTransition(OrderStatus current, OrderStatus next) {
        Set<OrderStatus> allowedNextStates = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());

        if (!allowedNextStates.contains(next)) {
            throw new IllegalStateException(
                    "Cannot transition order from " + current + " to " + next);
            //return false;
        }
        return true;
    }
}