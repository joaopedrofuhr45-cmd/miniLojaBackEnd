package com.miniloja.payment;

import com.miniloja.order.Order;
import com.miniloja.order.PaymentMethod;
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
