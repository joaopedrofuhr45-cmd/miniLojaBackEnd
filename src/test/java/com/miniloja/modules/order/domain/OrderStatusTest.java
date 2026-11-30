package com.miniloja.modules.order.domain;

import static com.miniloja.modules.order.domain.OrderStatus.CANCELED;
import static com.miniloja.modules.order.domain.OrderStatus.DELIVERED;
import static com.miniloja.modules.order.domain.OrderStatus.PAID;
import static com.miniloja.modules.order.domain.OrderStatus.PENDING;
import static com.miniloja.modules.order.domain.OrderStatus.SHIPPED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.miniloja.shared.address.Address;
import com.miniloja.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

class OrderStatusTest {

    @Test
    void transicoesValidas() {
        assertThat(PENDING.canTransitionTo(PAID)).isTrue();
        assertThat(PENDING.canTransitionTo(CANCELED)).isTrue();
        assertThat(PAID.canTransitionTo(SHIPPED)).isTrue();
        assertThat(PAID.canTransitionTo(CANCELED)).isTrue();
        assertThat(SHIPPED.canTransitionTo(DELIVERED)).isTrue();
    }

    @Test
    void transicoesInvalidas() {
        assertThat(PENDING.canTransitionTo(SHIPPED)).isFalse();
        assertThat(PENDING.canTransitionTo(DELIVERED)).isFalse();
        assertThat(PAID.canTransitionTo(PENDING)).isFalse();
        assertThat(SHIPPED.canTransitionTo(CANCELED)).isFalse();
    }

    @Test
    void estadosFinaisNaoMudamMais() {
        for (OrderStatus target : OrderStatus.values()) {
            assertThat(DELIVERED.canTransitionTo(target)).isFalse();
            assertThat(CANCELED.canTransitionTo(target)).isFalse();
        }
    }

    @Test
    void changeStatusInvalidoLanca422() {
        Order order = new Order(null, PaymentMethod.PIX, new Address("1", "r", "1", null, "b", "c", "SP"));
        assertThatThrownBy(() -> order.changeStatus(DELIVERED))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("PENDING");
        assertThat(order.getStatus()).isEqualTo(PENDING);
    }
}
