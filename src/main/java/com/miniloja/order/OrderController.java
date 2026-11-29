package com.miniloja.order;

import com.miniloja.common.dto.PageResponse;
import com.miniloja.order.domain.OrderStatus;
import com.miniloja.order.dto.CreateOrderRequest;
import com.miniloja.order.dto.OrderResponse;
import com.miniloja.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Pedidos do cliente logado. O userId SEMPRE vem do token, nunca de parâmetro. */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@AuthenticationPrincipal AuthenticatedUser principal,
                                @Valid @RequestBody CreateOrderRequest request) {
        return orderService.create(principal.id(), request);
    }

    /** O front lista os pedidos em {@code GET /api/orders/me}; a rota sem /me continua valendo. */
    @GetMapping({"", "/me"})
    public PageResponse<OrderResponse> list(@AuthenticationPrincipal AuthenticatedUser principal,
                                            @RequestParam(required = false) OrderStatus status,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return orderService.listMine(principal.id(), status, page, size);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@AuthenticationPrincipal AuthenticatedUser principal, @PathVariable Long id) {
        return orderService.getMine(principal.id(), id);
    }

    @PatchMapping("/{id}/cancel")
    public OrderResponse cancel(@AuthenticationPrincipal AuthenticatedUser principal, @PathVariable Long id) {
        return orderService.cancelMine(principal.id(), id);
    }
}
