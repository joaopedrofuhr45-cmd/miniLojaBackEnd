package com.miniloja.order.dto;

import com.miniloja.common.dto.AddressDto;
import com.miniloja.order.domain.Order;
import com.miniloja.order.domain.OrderItem;
import com.miniloja.order.domain.OrderStatus;
import com.miniloja.order.domain.PaymentMethod;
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
        static ItemResponse from(OrderItem i) {
            // getProduct().getId() não inicializa o proxy lazy
            return new ItemResponse(i.getProduct().getId(), i.getProductName(), i.getProductImageUrl(),
                    i.getQuantity(), i.getUnitPrice(), i.lineTotal());
        }
    }

    public static OrderResponse from(Order o) {
        return new OrderResponse(
                o.getId(), o.getStatus(), o.getCreatedAt(),
                o.getItems().stream().map(ItemResponse::from).toList(),
                o.getSubtotal(), o.getShippingFee(), o.getTotal(), o.getPaymentMethod(),
                AddressDto.from(o.getAddress()),
                o.getUser().getName());
    }
}
