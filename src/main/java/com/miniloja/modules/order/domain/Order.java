package com.miniloja.modules.order.domain;

import com.miniloja.shared.address.Address;
import com.miniloja.shared.exception.BusinessException;
import com.miniloja.modules.user.domain.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    /** Lock otimista: se duas requisições mudarem o mesmo pedido juntas, a segunda falha e faz rollback. */
    @Version
    @Setter(AccessLevel.NONE)
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "shipping_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal shippingFee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Embedded
    private Address address;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 50)   // listagens: carrega os itens de vários pedidos de uma vez (evita N+1)
    private List<OrderItem> items = new ArrayList<>();


    public Order(User user, PaymentMethod paymentMethod, Address address) {
        this.user = user;
        this.paymentMethod = paymentMethod;
        this.address = address;
    }

    public void addItem(OrderItem item) {
        items.add(item);
    }

    /** Muda o status respeitando a máquina de estados; transição inválida → 422. */
    public void changeStatus(OrderStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new BusinessException("Transição de status inválida: " + status + " → " + target);
        }
        this.status = target;
    }

    public void markPaid() {
        changeStatus(OrderStatus.PAID);
    }

    public void cancel() {
        changeStatus(OrderStatus.CANCELED);
    }
}
