package com.miniloja.order.dto;

import com.miniloja.order.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull(message = "Status é obrigatório")
        OrderStatus status
) {
}
