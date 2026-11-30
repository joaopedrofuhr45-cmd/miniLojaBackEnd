package com.miniloja.modules.order.dto;

import com.miniloja.modules.order.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull(message = "Status é obrigatório")
        OrderStatus status
) {
}
