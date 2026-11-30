package com.miniloja.modules.payment;

import com.miniloja.modules.order.domain.Order;

/** Porta de pagamento. Hoje só existe o mock; trocar por Mercado Pago/Stripe = nova implementação. */
public interface PaymentGateway {

    /** @return true se o pagamento foi aprovado na hora */
    boolean charge(Order order);
}
