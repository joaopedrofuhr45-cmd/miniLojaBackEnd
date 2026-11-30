package com.miniloja.modules.order;

import com.miniloja.modules.order.domain.OrderStatus;
import com.miniloja.modules.order.dto.OrderResponse;
import com.miniloja.modules.order.dto.OrderSummaryResponse;
import com.miniloja.modules.order.dto.UpdateStatusRequest;
import com.miniloja.shared.web.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<PageResponse<OrderResponse>> list(@RequestParam(required = false) String search,
                                            @RequestParam(required = false) OrderStatus status,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orderService.adminList(search, status, page, size));
    }

    // declarado antes de "/{id}" só por clareza; o Spring já prioriza o caminho literal
    @GetMapping("/summary")
    public ResponseEntity<OrderSummaryResponse> summary() {
        return ResponseEntity.ok(orderService.summary());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.adminGet(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(orderService.updateStatus(id, request.status()));
    }
}
