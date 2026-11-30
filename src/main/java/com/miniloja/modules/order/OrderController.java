package com.miniloja.modules.order;

import com.miniloja.modules.auth.security.AuthenticatedUser;
import com.miniloja.modules.order.domain.OrderStatus;
import com.miniloja.modules.order.dto.CreateOrderRequest;
import com.miniloja.modules.order.dto.OrderResponse;
import com.miniloja.shared.web.PageResponse;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Pedidos do cliente logado. O userId SEMPRE vem do token, nunca de parâmetro. */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> create(@AuthenticationPrincipal AuthenticatedUser principal,
                                @Valid @RequestBody CreateOrderRequest request) {
        OrderResponse created = orderService.create(principal.id(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** O front lista os pedidos em {@code GET /api/orders/me}; a rota sem /me continua valendo. */
    @GetMapping({"", "/me"})
    public ResponseEntity<PageResponse<OrderResponse>> list(@AuthenticationPrincipal AuthenticatedUser principal,
                                            @RequestParam(required = false) OrderStatus status,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orderService.listMine(principal.id(), status, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> get(@AuthenticationPrincipal AuthenticatedUser principal, @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getMine(principal.id(), id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancel(@AuthenticationPrincipal AuthenticatedUser principal, @PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancelMine(principal.id(), id));
    }
}
