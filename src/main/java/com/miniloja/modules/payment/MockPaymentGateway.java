package com.miniloja.modules.payment;

import com.miniloja.modules.order.domain.Order;
import com.miniloja.modules.order.domain.PaymentMethod;
import org.springframework.stereotype.Component;

/**
 * Simulação (sem dinheiro de verdade): PIX e cartão aprovam na hora;
 * boleto fica PENDING (o admin marca como pago no painel).
 */
@Component
public class MockPaymentGateway implements PaymentGateway {

    @Override
    public boolean charge(Order order) {
        return order.getPaymentMethod() == PaymentMethod.PIX
                || order.getPaymentMethod() == PaymentMethod.CARD;
    }
}
