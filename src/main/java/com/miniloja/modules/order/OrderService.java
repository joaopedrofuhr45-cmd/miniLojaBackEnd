package com.miniloja.modules.order;

import com.miniloja.modules.order.domain.Order;
import com.miniloja.modules.order.domain.OrderItem;
import com.miniloja.modules.order.domain.OrderRepository;
import com.miniloja.modules.order.domain.OrderSpecs;
import com.miniloja.modules.order.domain.OrderStatus;
import com.miniloja.modules.order.dto.CreateOrderRequest;
import com.miniloja.modules.order.dto.OrderResponse;
import com.miniloja.modules.order.dto.OrderSummaryResponse;
import com.miniloja.modules.order.mapper.OrderMapper;
import com.miniloja.modules.payment.PaymentGateway;
import com.miniloja.modules.product.domain.Product;
import com.miniloja.modules.product.domain.ProductRepository;
import com.miniloja.shared.address.AddressMapper;
import com.miniloja.shared.exception.BusinessException;
import com.miniloja.shared.exception.NotFoundException;
import com.miniloja.shared.web.PageResponse;
import com.miniloja.shared.web.Pagination;
import com.miniloja.modules.store.StoreProperties;
import com.miniloja.modules.user.domain.User;
import com.miniloja.modules.user.domain.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Map;
import java.util.TreeMap;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PaymentGateway paymentGateway;
    private final StoreProperties store;
    private final OrderMapper orderMapper;
    private final AddressMapper addressMapper;

    /**
     * Cria o pedido. Tudo numa transação: se qualquer item falhar (produto inativo, estoque insuficiente),
     * a baixa de estoque dos itens anteriores é desfeita junto (rollback).
     */
    @Transactional
    public OrderResponse create(Long userId, CreateOrderRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));

        // junta itens repetidos e processa em ordem de id: ordem fixa evita deadlock entre pedidos simultâneos
        Map<Long, Integer> quantities = new TreeMap<>();
        req.items().forEach(i -> quantities.merge(i.productId(), i.quantity(), Integer::sum));

        Order order = new Order(user, req.paymentMethod(), addressMapper.toEntity(req.address()));
        BigDecimal subtotal = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            Product product = productRepository.findByIdAndActiveTrue(entry.getKey())
                    .orElseThrow(() -> new BusinessException("Produto indisponível: " + entry.getKey()));

            // baixa atômica no banco: o UPDATE só vale se ainda tem estoque (protege contra compra simultânea)
            if (productRepository.decreaseStock(product.getId(), entry.getValue()) == 0) {
                throw new BusinessException("Estoque insuficiente para: " + product.getName());
            }

            // preço SEMPRE do banco, nunca do request
            OrderItem item = new OrderItem(order, product, entry.getValue());
            order.addItem(item);
            subtotal = subtotal.add(item.lineTotal());
        }

        BigDecimal shipping = subtotal.compareTo(store.freeShippingThreshold()) >= 0
                ? BigDecimal.ZERO
                : store.shippingFee();
        order.setSubtotal(subtotal);
        order.setShippingFee(shipping);
        order.setTotal(subtotal.add(shipping));

        orderRepository.save(order);

        // guarda como "último endereço" para pré-preencher o próximo checkout
        user.setAddress(addressMapper.toEntity(req.address()));

        if (paymentGateway.charge(order)) {
            order.markPaid();
        }
        return orderMapper.toResponse(order);
    }

    // ---------- cliente ----------

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> listMine(Long userId, OrderStatus status, int page, int size) {
        Specification<Order> spec = Specification.where(OrderSpecs.ofUser(userId)).and(OrderSpecs.withStatus(status));
        return PageResponse.from(orderRepository
                .findAll(spec, Pagination.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id"))))
                .map(orderMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public OrderResponse getMine(Long userId, Long orderId) {
        // pedido de outro usuário = 404 (não revela que existe)
        return orderRepository.findByIdAndUserId(orderId, userId)
                .map(orderMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado"));
    }

    @Transactional
    public OrderResponse cancelMine(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado"));
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException("Só é possível cancelar pedidos pendentes");
        }
        order.cancel();
        restock(order);
        return orderMapper.toResponse(order);
    }

    // ---------- admin ----------

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> adminList(String search, OrderStatus status, int page, int size) {
        Specification<Order> spec = Specification.where(OrderSpecs.search(search)).and(OrderSpecs.withStatus(status));
        return PageResponse.from(orderRepository
                .findAll(spec, Pagination.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id"))))
                .map(orderMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public OrderResponse adminGet(Long orderId) {
        return orderRepository.findWithUserById(orderId)
                .map(orderMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado"));
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, OrderStatus target) {
        Order order = orderRepository.findWithUserById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado"));
        order.changeStatus(target);          // valida a máquina de estados (422 se inválida)
        if (target == OrderStatus.CANCELED) {
            restock(order);
        }
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderSummaryResponse summary() {
        long pending = 0;
        long paid = 0;
        long shipped = 0;
        for (OrderRepository.StatusCount sc : orderRepository.countByStatus()) {
            switch (sc.getStatus()) {
                case PENDING -> pending = sc.getTotal();
                case PAID -> paid = sc.getTotal();
                case SHIPPED -> shipped = sc.getTotal();
                default -> { }
            }
        }
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        BigDecimal revenue = orderRepository.sumTotal(monthStart,
                EnumSet.of(OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.DELIVERED));
        return new OrderSummaryResponse(pending, paid, shipped, revenue);
    }

    // ---------- helpers ----------

    /** Devolve ao estoque o que o pedido cancelado tinha reservado. */
    private void restock(Order order) {
        order.getItems().forEach(item ->
                productRepository.increaseStock(item.getProduct().getId(), item.getQuantity()));
    }
}
