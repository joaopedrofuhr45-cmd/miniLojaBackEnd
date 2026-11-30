package com.miniloja.modules.order.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Máquina de estados do pedido:
 * PENDING → PAID | CANCELED ; PAID → SHIPPED | CANCELED ; SHIPPED → DELIVERED ; DELIVERED e CANCELED são finais.
 */
public enum OrderStatus {
    PENDING,
    PAID,
    SHIPPED,
    DELIVERED,
    CANCELED;

    public Set<OrderStatus> allowedNext() {
        return switch (this) {
            case PENDING -> EnumSet.of(PAID, CANCELED);
            case PAID -> EnumSet.of(SHIPPED, CANCELED);
            case SHIPPED -> EnumSet.of(DELIVERED);
            case DELIVERED, CANCELED -> EnumSet.noneOf(OrderStatus.class);
        };
    }

    public boolean canTransitionTo(OrderStatus target) {
        return allowedNext().contains(target);
    }
}
