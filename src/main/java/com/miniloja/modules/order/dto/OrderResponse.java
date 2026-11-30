package com.miniloja.modules.order.dto;

import com.miniloja.modules.order.domain.OrderStatus;
import com.miniloja.modules.order.domain.PaymentMethod;
import com.miniloja.shared.address.AddressDto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Bate com {@code Order} do front (o frete se chama {@code shipping} no JSON). */
public record OrderResponse(
        Long id,
        OrderStatus status,
        LocalDateTime createdAt,
        List<ItemResponse> items,
        BigDecimal subtotal,
        BigDecimal shipping,
        BigDecimal total,
        PaymentMethod paymentMethod,
        AddressDto address,
        String customerName
) {

    public record ItemResponse(
            Long productId,
            String name,
            String imageUrl,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal
    ) {
    }
}
