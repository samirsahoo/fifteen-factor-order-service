package com.samirsahoo.fifteenfactor.orders.api;

import com.samirsahoo.fifteenfactor.orders.domain.Order;
import com.samirsahoo.fifteenfactor.orders.service.OrderService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Factor 7 (Port Binding): this controller is the service's entire
 * exposed surface - reachable over HTTP on whatever port the embedded
 * Tomcat binds to (${PORT}, see application.yml). There is no separate
 * app-server deployment step; the jar built by `mvnw package` is the
 * complete, self-contained service.
 */
@RestController
@RequestMapping("/orders")
@SecurityRequirement(name = "bearer-jwt")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        Order order = orderService.createOrder(request.sku(), request.quantity(), request.currency());
        return ResponseEntity.created(URI.create("/orders/" + order.getId())).body(OrderResponse.from(order));
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(@PathVariable String orderId) {
        return OrderResponse.from(orderService.getOrder(orderId));
    }

    @GetMapping
    public List<OrderResponse> listOrders() {
        return orderService.listOrders().stream().map(OrderResponse::from).toList();
    }

    @PostMapping("/{orderId}/cancel")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponse cancelOrder(@PathVariable String orderId) {
        return OrderResponse.from(orderService.cancelOrder(orderId));
    }
}
