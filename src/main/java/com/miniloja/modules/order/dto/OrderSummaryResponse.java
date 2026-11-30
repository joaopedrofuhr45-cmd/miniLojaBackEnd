package com.miniloja.modules.order.dto;

import java.math.BigDecimal;

/** Cards do topo do painel admin. monthRevenue = pedidos PAID/SHIPPED/DELIVERED criados no mês atual. */
public record OrderSummaryResponse(long pending, long paid, long shipped, BigDecimal monthRevenue) {
}
