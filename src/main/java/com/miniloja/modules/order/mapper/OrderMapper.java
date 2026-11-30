package com.miniloja.modules.order.mapper;

import com.miniloja.modules.order.domain.Order;
import com.miniloja.modules.order.domain.OrderItem;
import com.miniloja.modules.order.dto.OrderResponse;
import com.miniloja.modules.order.dto.OrderResponse.ItemResponse;
import com.miniloja.shared.address.AddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    private final AddressMapper addressMapper;

    public OrderResponse toResponse(Order o) {
        return new OrderResponse(
                o.getId(), o.getStatus(), o.getCreatedAt(),
                o.getItems().stream().map(this::toItemResponse).toList(),
                o.getSubtotal(), o.getShippingFee(), o.getTotal(), o.getPaymentMethod(),
                addressMapper.toDto(o.getAddress()),
                o.getUser().getName());
    }

    public ItemResponse toItemResponse(OrderItem i) {
        // getProduct().getId() não inicializa o proxy lazy
        return new ItemResponse(i.getProduct().getId(), i.getProductName(), i.getProductImageUrl(),
                i.getQuantity(), i.getUnitPrice(), i.lineTotal());
    }
}
