package com.miniloja.modules.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.miniloja.modules.category.Category;
import com.miniloja.modules.order.domain.Order;
import com.miniloja.modules.order.domain.OrderItem;
import com.miniloja.modules.order.domain.OrderRepository;
import com.miniloja.modules.order.domain.OrderStatus;
import com.miniloja.modules.order.domain.PaymentMethod;
import com.miniloja.modules.order.dto.CreateOrderRequest;
import com.miniloja.modules.order.dto.CreateOrderRequest.ItemRequest;
import com.miniloja.modules.order.dto.OrderResponse;
import com.miniloja.modules.order.mapper.OrderMapper;
import com.miniloja.modules.payment.PaymentGateway;
import com.miniloja.modules.product.domain.Product;
import com.miniloja.modules.product.domain.ProductRepository;
import com.miniloja.shared.address.AddressDto;
import com.miniloja.shared.address.AddressMapper;
import com.miniloja.shared.exception.BusinessException;
import com.miniloja.shared.exception.NotFoundException;
import com.miniloja.modules.store.StoreProperties;
import com.miniloja.modules.user.domain.Role;
import com.miniloja.modules.user.domain.User;
import com.miniloja.modules.user.domain.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceTest {

    @Mock OrderRepository orderRepository;
    @Mock ProductRepository productRepository;
    @Mock UserRepository userRepository;
    @Mock PaymentGateway paymentGateway;

    // frete 15,00; grátis a partir de 199,00; 10x; 7 dias
    final StoreProperties store = new StoreProperties(new BigDecimal("15.00"), new BigDecimal("199.00"), 10, 7);

    final AddressMapper addressMapper = new AddressMapper();

    OrderService service;
    User user;

    @BeforeEach
    void setUp() {
        service = new OrderService(orderRepository, productRepository, userRepository, paymentGateway, store,
                new OrderMapper(addressMapper), addressMapper);
        user = new User("João", "joao@email.com", "hash", Role.USER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(paymentGateway.charge(any())).thenReturn(false);
    }

    @Test
    void calculaSubtotalFreteETotalComPrecoDoBanco() {
        produto(10L, "Produto 10", "50.00");
        when(productRepository.decreaseStock(10L, 2)).thenReturn(1);

        OrderResponse r = service.create(1L, pedido(new ItemRequest(10L, 2)));

        assertThat(r.subtotal()).isEqualByComparingTo("100.00");
        assertThat(r.shipping()).isEqualByComparingTo("15.00");
        assertThat(r.total()).isEqualByComparingTo("115.00");
        assertThat(r.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(r.items()).hasSize(1);
        assertThat(r.items().get(0).unitPrice()).isEqualByComparingTo("50.00");
    }

    @Test
    void freteGratisNoLimite() {
        produto(10L, "Produto 10", "99.50");
        when(productRepository.decreaseStock(10L, 2)).thenReturn(1);

        OrderResponse r = service.create(1L, pedido(new ItemRequest(10L, 2)));   // 199,00 = limite

        assertThat(r.shipping()).isEqualByComparingTo("0");
        assertThat(r.total()).isEqualByComparingTo("199.00");
    }

    @Test
    void estoqueInsuficienteLancaErroENaoSalvaPedido() {
        produto(10L, "Produto 10", "50.00");
        when(productRepository.decreaseStock(10L, 5)).thenReturn(0);

        assertThatThrownBy(() -> service.create(1L, pedido(new ItemRequest(10L, 5))))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Estoque insuficiente");
        verify(orderRepository, never()).save(any());
    }

    @Test
    void produtoInativoOuInexistenteEhRecusado() {
        when(productRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(1L, pedido(new ItemRequest(99L, 1))))
                .isInstanceOf(BusinessException.class);
        verify(productRepository, never()).decreaseStock(anyLong(), anyInt());
    }

    @Test
    void itensRepetidosSaoSomados() {
        produto(10L, "Produto 10", "10.00");
        when(productRepository.decreaseStock(10L, 3)).thenReturn(1);

        OrderResponse r = service.create(1L, pedido(new ItemRequest(10L, 1), new ItemRequest(10L, 2)));

        assertThat(r.items()).hasSize(1);
        assertThat(r.items().get(0).quantity()).isEqualTo(3);
    }

    @Test
    void pagamentoAprovadoMarcaComoPago() {
        produto(10L, "Produto 10", "50.00");
        when(productRepository.decreaseStock(10L, 1)).thenReturn(1);
        when(paymentGateway.charge(any())).thenReturn(true);

        OrderResponse r = service.create(1L, pedido(new ItemRequest(10L, 1)));

        assertThat(r.status()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void salvaEnderecoComoUltimoEnderecoDoUsuario() {
        produto(10L, "Produto 10", "50.00");
        when(productRepository.decreaseStock(10L, 1)).thenReturn(1);

        service.create(1L, pedido(new ItemRequest(10L, 1)));

        assertThat(user.getAddress()).isNotNull();
        assertThat(user.getAddress().getCity()).isEqualTo("Maracaí");
    }

    @Test
    void cancelarPedidoPendenteDevolveEstoque() {
        Order order = pedidoPendenteComItem(10L, 3);
        when(orderRepository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.of(order));

        OrderResponse r = service.cancelMine(1L, 5L);

        assertThat(r.status()).isEqualTo(OrderStatus.CANCELED);
        verify(productRepository).increaseStock(10L, 3);
    }

    @Test
    void usuarioNaoCancelaPedidoJaPago() {
        Order order = pedidoPendenteComItem(10L, 3);
        order.markPaid();
        when(orderRepository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.cancelMine(1L, 5L)).isInstanceOf(BusinessException.class);
        verify(productRepository, never()).increaseStock(anyLong(), anyInt());
    }

    @Test
    void pedidoDeOutroUsuarioEh404() {
        when(orderRepository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getMine(1L, 5L)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service.cancelMine(1L, 5L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void adminCancelarPedidoPagoDevolveEstoque() {
        Order order = pedidoPendenteComItem(10L, 2);
        order.markPaid();
        when(orderRepository.findWithUserById(5L)).thenReturn(Optional.of(order));

        OrderResponse r = service.updateStatus(5L, OrderStatus.CANCELED);

        assertThat(r.status()).isEqualTo(OrderStatus.CANCELED);
        verify(productRepository).increaseStock(10L, 2);
    }

    @Test
    void adminTransicaoInvalidaEh422() {
        Order order = pedidoPendenteComItem(10L, 2);
        when(orderRepository.findWithUserById(5L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.updateStatus(5L, OrderStatus.DELIVERED))
                .isInstanceOf(BusinessException.class);
        verify(productRepository, never()).increaseStock(eq(10L), anyInt());
    }

    // ---------- helpers ----------

    private Product produto(Long id, String nome, String preco) {
        Product p = new Product(nome, null, new BigDecimal(preco), null, 100, null, new Category("Cat"));
        setId(p, id);
        when(productRepository.findByIdAndActiveTrue(id)).thenReturn(Optional.of(p));
        return p;
    }

    private Order pedidoPendenteComItem(Long productId, int qty) {
        Product p = new Product("Produto", null, new BigDecimal("50.00"), null, 0, null, new Category("Cat"));
        setId(p, productId);
        Order order = new Order(user, PaymentMethod.BOLETO, addressMapper.toEntity(endereco()));
        order.addItem(new OrderItem(order, p, qty));
        order.setSubtotal(new BigDecimal("50.00").multiply(BigDecimal.valueOf(qty)));
        order.setShippingFee(BigDecimal.ZERO);
        order.setTotal(order.getSubtotal());
        return order;
    }

    private CreateOrderRequest pedido(ItemRequest... itens) {
        return new CreateOrderRequest(List.of(itens), endereco(), PaymentMethod.BOLETO);
    }

    private AddressDto endereco() {
        return new AddressDto("19840-000", "Rua A", "10", null, "Centro", "Maracaí", "sp");
    }

    /** id é gerado pelo banco; nos testes injetamos por reflexão. */
    private static void setId(Object entity, Long id) {
        try {
            var f = entity.getClass().getDeclaredField("id");
            f.setAccessible(true);
            f.set(entity, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
