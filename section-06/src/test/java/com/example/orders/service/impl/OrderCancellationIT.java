package com.example.orders.service.impl;

import com.example.orders.IntegrationTestBase;
import com.example.orders.domain.Order;
import com.example.orders.domain.OrderStatus;
import com.example.orders.dto.CreateOrderItemRequest;
import com.example.orders.dto.CreateOrderRequest;
import com.example.orders.repository.OrderRepository;
import com.example.orders.service.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Transactional
class OrderCancellationIT extends IntegrationTestBase {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    @DisplayName("cancelOrder: PENDING order is cancelled successfully")
    void cancelOrder_pendingOrder_statusBecomesCancelled() {
        UUID orderId = createOrderWithStatus(OrderStatus.PENDING);

        orderService.cancelOrder(orderId);

        Order order = orderRepository.findById(orderId).orElseThrow();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("cancelOrder: CONFIRMED order is cancelled successfully")
    void cancelOrder_confirmedOrder_statusBecomesCancelled() {
        UUID orderId = createOrderWithStatus(OrderStatus.CONFIRMED);

        orderService.cancelOrder(orderId);

        Order order = orderRepository.findById(orderId).orElseThrow();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("cancelOrder: SHIPPED order cannot be cancelled")
    void cancelOrder_shippedOrder_throwsIllegalArgumentException() {
        UUID orderId = createOrderWithStatus(OrderStatus.SHIPPED);

        assertThatThrownBy(() -> orderService.cancelOrder(orderId))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("cancelOrder: DELIVERED order cannot be cancelled")
    void cancelOrder_deliveredOrder_throwsIllegalArgumentException() {
        UUID orderId = createOrderWithStatus(OrderStatus.DELIVERED);

        assertThatThrownBy(() -> orderService.cancelOrder(orderId))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("cancelOrder: already CANCELLED order cannot be cancelled again")
    void cancelOrder_alreadyCancelled_throwsIllegalArgumentException() {
        UUID orderId = createOrderWithStatus(OrderStatus.CANCELLED);

        assertThatThrownBy(() -> orderService.cancelOrder(orderId))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /**
     * Creates an order via the service, then updates its status directly
     * in the repository to set up the desired precondition.
     */
    private UUID createOrderWithStatus(OrderStatus status) {
        CreateOrderRequest request = new CreateOrderRequest(
                1L,
                List.of(new CreateOrderItemRequest(100L, 1)),
                "123 Test St"
        );
        UUID orderId = orderService.createOrder(request);

        if (status != OrderStatus.PENDING) {
            Order order = orderRepository.findById(orderId).orElseThrow();
            order.setStatus(status);
            orderRepository.saveAndFlush(order);
        }

        return orderId;
    }
}
