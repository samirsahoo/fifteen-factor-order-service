package com.samirsahoo.fifteenfactor.orders.service;

import com.samirsahoo.fifteenfactor.orders.common.OrderNotFoundException;
import com.samirsahoo.fifteenfactor.orders.domain.Order;
import com.samirsahoo.fifteenfactor.orders.domain.OrderRepository;
import com.samirsahoo.fifteenfactor.orders.events.OrderCreatedEvent;
import com.samirsahoo.fifteenfactor.orders.events.OrderEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private PricingClient pricingClient;
    @Mock
    private OrderEventPublisher eventPublisher;

    private OrderServiceImpl orderService;

    @Test
    void createOrderPersistsAndPublishesEvent() {
        orderService = new OrderServiceImpl(orderRepository, pricingClient, eventPublisher);
        when(pricingClient.unitPriceCents("WIDGET-1", "USD")).thenReturn(1500L);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order order = orderService.createOrder("WIDGET-1", 3, "USD");

        assertThat(order.getUnitPriceCents()).isEqualTo(1500L);
        assertThat(order.totalCents()).isEqualTo(4500L);

        ArgumentCaptor<OrderCreatedEvent> eventCaptor = ArgumentCaptor.forClass(OrderCreatedEvent.class);
        verify(eventPublisher).publish(eventCaptor.capture());
        assertThat(eventCaptor.getValue().totalCents()).isEqualTo(4500L);
    }

    @Test
    void getOrderThrowsWhenMissing() {
        orderService = new OrderServiceImpl(orderRepository, pricingClient, eventPublisher);
        when(orderRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrder("missing"))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void cancelOrderTransitionsStatus() {
        orderService = new OrderServiceImpl(orderRepository, pricingClient, eventPublisher);
        Order existing = new Order("WIDGET-1", 1, 1000L, "USD");
        when(orderRepository.findById(existing.getId())).thenReturn(Optional.of(existing));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order cancelled = orderService.cancelOrder(existing.getId());

        assertThat(cancelled.getStatus().name()).isEqualTo("CANCELLED");
        assertThat(cancelled.getCancelledAt()).isNotNull();
        verifyNoInteractions(eventPublisher);
    }
}
